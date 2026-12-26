package com.foodorder.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.foodorder.common.BusinessException;
import com.foodorder.common.OrderStatus;
import com.foodorder.dto.response.OrderDetailVO;
import com.foodorder.entity.Order;
import com.foodorder.entity.RefundRequest;
import com.foodorder.mapper.OrderMapper;
import com.foodorder.mapper.RefundRequestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * 退款申请、商家审核和平台介入。只做结果登记。
 */
@Service
@RequiredArgsConstructor
public class RefundService {

    private static final Set<String> REFUNDABLE = Set.of(
            OrderStatus.PAID.name(),
            OrderStatus.ACCEPTED.name(),
            OrderStatus.PREPARING.name(),
            OrderStatus.READY.name(),
            OrderStatus.ASSIGNED.name(),
            OrderStatus.WAIT_PICKUP.name(),
            OrderStatus.DELIVERING.name(),
            OrderStatus.DELIVERED.name(),
            OrderStatus.COMPLETED.name()
    );

    private static final Set<String> REASONS = Set.of(
            "MERCHANT_NOT_ACCEPT", "MISSING_ITEM", "QUALITY", "DELIVERY", "OTHER"
    );

    private final RefundRequestMapper refundRequestMapper;
    private final OrderMapper orderMapper;
    private final OrderService orderService;
    private final StaffAccess staffAccess;

    @Transactional
    public OrderDetailVO apply(Long userId, Long orderId, String reasonType, BigDecimal amount, String description) {
        Order order = ownOrder(userId, orderId);
        if (!REFUNDABLE.contains(order.getStatus())) {
            throw new BusinessException("当前订单不能申请退款");
        }
        if (openRefund(orderId) != null) {
            throw new BusinessException("该订单已有处理中的退款申请");
        }
        if (!StringUtils.hasText(reasonType) || !REASONS.contains(reasonType)) {
            throw new BusinessException("请选择退款原因");
        }
        if (!StringUtils.hasText(description)) {
            throw new BusinessException("请填写问题描述");
        }
        BigDecimal applyAmount = amount == null ? order.getPayAmount() : amount;
        if (applyAmount.compareTo(BigDecimal.ZERO) <= 0 || applyAmount.compareTo(order.getPayAmount()) > 0) {
            throw new BusinessException("退款金额必须大于 0 且不能超过实付金额");
        }
        RefundRequest refund = new RefundRequest();
        refund.setOrderId(order.getId());
        refund.setUserId(userId);
        refund.setStoreId(order.getStoreId());
        refund.setReasonType(reasonType);
        refund.setAmount(applyAmount);
        refund.setDescription(description.trim());
        refund.setOriginalStatus(order.getStatus());
        refund.setStatus("PENDING");
        refund.setCreatedAt(LocalDateTime.now());
        refundRequestMapper.insert(refund);

        order.setStatus(OrderStatus.REFUNDING.name());
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        return orderService.getDetail(userId, orderId);
    }

    @Transactional
    public OrderDetailVO escalate(Long userId, Long orderId) {
        Order order = ownOrder(userId, orderId);
        RefundRequest refund = latest(orderId);
        if (refund == null || !refund.getUserId().equals(userId)) {
            throw new BusinessException("没有可申请平台介入的退款");
        }
        if (!"MERCHANT_REJECTED".equals(refund.getStatus())) {
            throw new BusinessException("商家拒绝后才能申请平台介入");
        }
        refund.setStatus("PLATFORM");
        refundRequestMapper.updateById(refund);
        order.setStatus(OrderStatus.REFUNDING.name());
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        return orderService.getDetail(userId, orderId);
    }

    public List<RefundRequest> list(Long storeId, String status) {
        StaffAccess.Staff staff = staffAccess.current();
        LambdaQueryWrapper<RefundRequest> wrapper = new LambdaQueryWrapper<RefundRequest>()
                .orderByDesc(RefundRequest::getCreatedAt);
        if (staff.isRider() || staff.isKitchen()) {
            throw new BusinessException(403, "无权查看退款");
        }
        Long bound = staff.boundStoreId();
        if (bound != null) {
            wrapper.eq(RefundRequest::getStoreId, bound);
        } else if (storeId != null) {
            wrapper.eq(RefundRequest::getStoreId, storeId);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(RefundRequest::getStatus, status);
        }
        return refundRequestMapper.selectList(wrapper);
    }

    @Transactional
    public RefundRequest merchantDecide(Long refundId, boolean approve, String opinion) {
        StaffAccess.Staff staff = staffAccess.current();
        if (!staff.isPlatform() && !staff.isMerchant()) {
            throw new BusinessException(403, "只有商家可以审核退款");
        }
        RefundRequest refund = must(refundId);
        staff.assertStore(refund.getStoreId());
        if (!"PENDING".equals(refund.getStatus())) {
            throw new BusinessException("该退款申请已处理");
        }
        if (!StringUtils.hasText(opinion) && !approve) {
            throw new BusinessException("拒绝退款时需要填写处理意见");
        }
        refund.setMerchantOpinion(opinion);
        if (approve) {
            markRefunded(refund);
        } else {
            refund.setStatus("MERCHANT_REJECTED");
            refund.setHandledAt(LocalDateTime.now());
            refundRequestMapper.updateById(refund);
            restoreOrder(refund);
        }
        return refund;
    }

    @Transactional
    public RefundRequest platformDecide(Long refundId, boolean approve, String opinion) {
        StaffAccess.Staff staff = staffAccess.current();
        if (!staff.isPlatform()) {
            throw new BusinessException(403, "只有平台管理员可以处理争议");
        }
        RefundRequest refund = must(refundId);
        if (!"PLATFORM".equals(refund.getStatus())) {
            throw new BusinessException("该退款不在平台介入中");
        }
        if (!StringUtils.hasText(opinion)) {
            throw new BusinessException("请填写处理决定");
        }
        refund.setAdminOpinion(opinion.trim());
        if (approve) {
            markRefunded(refund);
        } else {
            refund.setStatus("REJECTED");
            refund.setHandledAt(LocalDateTime.now());
            refundRequestMapper.updateById(refund);
            restoreOrder(refund);
        }
        return refund;
    }

    private void markRefunded(RefundRequest refund) {
        refund.setStatus("APPROVED");
        refund.setHandledAt(LocalDateTime.now());
        refundRequestMapper.updateById(refund);
        Order order = orderMapper.selectById(refund.getOrderId());
        if (order == null) {
            return;
        }
        order.setStatus(OrderStatus.REFUNDED.name());
        order.setPayStatus("REFUNDED");
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    private void restoreOrder(RefundRequest refund) {
        Order order = orderMapper.selectById(refund.getOrderId());
        if (order == null) {
            return;
        }
        order.setStatus(refund.getOriginalStatus());
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    private RefundRequest openRefund(Long orderId) {
        return refundRequestMapper.selectOne(new LambdaQueryWrapper<RefundRequest>()
                .eq(RefundRequest::getOrderId, orderId)
                .in(RefundRequest::getStatus, "PENDING", "PLATFORM")
                .last("limit 1"));
    }

    private RefundRequest latest(Long orderId) {
        return refundRequestMapper.selectOne(new LambdaQueryWrapper<RefundRequest>()
                .eq(RefundRequest::getOrderId, orderId)
                .orderByDesc(RefundRequest::getId)
                .last("limit 1"));
    }

    private RefundRequest must(Long id) {
        RefundRequest refund = refundRequestMapper.selectById(id);
        if (refund == null) {
            throw new BusinessException("退款申请不存在");
        }
        return refund;
    }

    private Order ownOrder(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException("订单不存在");
        }
        return order;
    }
}
