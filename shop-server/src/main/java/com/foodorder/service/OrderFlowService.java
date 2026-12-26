package com.foodorder.service;

import com.foodorder.common.BusinessException;
import com.foodorder.common.OrderStatus;
import com.foodorder.dto.response.OrderDetailVO;
import com.foodorder.entity.AdminRole;
import com.foodorder.entity.AdminUser;
import com.foodorder.entity.Order;
import com.foodorder.entity.RefundRequest;
import com.foodorder.mapper.AdminRoleMapper;
import com.foodorder.mapper.AdminUserMapper;
import com.foodorder.mapper.OrderMapper;
import com.foodorder.mapper.RefundRequestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * 订单履约状态机：商家接单、后厨出餐、骑手配送。禁止跳步。
 */
@Service
@RequiredArgsConstructor
public class OrderFlowService {

    private static final Set<String> FROZEN = Set.of(
            OrderStatus.REFUNDING.name(),
            OrderStatus.REFUNDED.name(),
            OrderStatus.CANCELLED.name(),
            OrderStatus.REJECTED.name(),
            OrderStatus.COMPLETED.name()
    );

    private final OrderMapper orderMapper;
    private final OrderService orderService;
    private final StaffAccess staffAccess;
    private final AdminUserMapper adminUserMapper;
    private final AdminRoleMapper adminRoleMapper;
    private final RefundRequestMapper refundRequestMapper;

    @Transactional
    public OrderDetailVO accept(Long orderId) {
        StaffAccess.Staff staff = staffAccess.current();
        if (!staff.isPlatform() && !staff.isMerchant()) {
            throw new BusinessException(403, "只有商家可以接单");
        }
        Order order = load(orderId);
        staff.assertStore(order.getStoreId());
        require(order, OrderStatus.PAID, "只有待接单的订单可以接单");
        order.setStatus(OrderStatus.ACCEPTED.name());
        touch(order);
        return detail(orderId);
    }

    @Transactional
    public OrderDetailVO reject(Long orderId, String reason) {
        StaffAccess.Staff staff = staffAccess.current();
        if (!staff.isPlatform() && !staff.isMerchant()) {
            throw new BusinessException(403, "只有商家可以拒单");
        }
        if (!StringUtils.hasText(reason)) {
            throw new BusinessException("拒绝订单时需要填写原因");
        }
        Order order = load(orderId);
        staff.assertStore(order.getStoreId());
        require(order, OrderStatus.PAID, "只有待接单的订单可以拒绝");
        order.setStatus(OrderStatus.REJECTED.name());
        order.setRejectReason(reason.trim());
        order.setPayStatus("REFUNDED");
        touch(order);

        RefundRequest refund = new RefundRequest();
        refund.setOrderId(order.getId());
        refund.setUserId(order.getUserId());
        refund.setStoreId(order.getStoreId());
        refund.setReasonType("MERCHANT_NOT_ACCEPT");
        refund.setAmount(order.getPayAmount());
        refund.setDescription("商家拒单：" + reason.trim());
        refund.setOriginalStatus(OrderStatus.PAID.name());
        refund.setStatus("APPROVED");
        refund.setMerchantOpinion(reason.trim());
        refund.setCreatedAt(LocalDateTime.now());
        refund.setHandledAt(LocalDateTime.now());
        refundRequestMapper.insert(refund);
        return detail(orderId);
    }

    @Transactional
    public OrderDetailVO startCooking(Long orderId) {
        StaffAccess.Staff staff = requireKitchen();
        Order order = load(orderId);
        staff.assertStore(order.getStoreId());
        require(order, OrderStatus.ACCEPTED, "商家接单后才能开始制作");
        order.setStatus(OrderStatus.PREPARING.name());
        order.setCookStartAt(LocalDateTime.now());
        touch(order);
        return detail(orderId);
    }

    @Transactional
    public OrderDetailVO finishCooking(Long orderId) {
        StaffAccess.Staff staff = requireKitchen();
        Order order = load(orderId);
        staff.assertStore(order.getStoreId());
        require(order, OrderStatus.PREPARING, "只有制作中的订单可以确认出餐");
        order.setStatus(OrderStatus.READY.name());
        order.setCookFinishAt(LocalDateTime.now());
        touch(order);
        return detail(orderId);
    }

    @Transactional
    public OrderDetailVO reportIssue(Long orderId, String message) {
        StaffAccess.Staff staff = requireKitchen();
        if (!StringUtils.hasText(message)) {
            throw new BusinessException("请填写无法制作的原因");
        }
        Order order = load(orderId);
        staff.assertStore(order.getStoreId());
        if (!Set.of(OrderStatus.ACCEPTED.name(), OrderStatus.PREPARING.name()).contains(order.getStatus())) {
            throw new BusinessException("当前状态不能上报制作异常");
        }
        order.setKitchenIssue(message.trim());
        touch(order);
        return detail(orderId);
    }

    @Transactional
    public OrderDetailVO assignRider(Long orderId, Long riderId) {
        StaffAccess.Staff staff = staffAccess.current();
        if (!staff.isPlatform() && !staff.isMerchant()) {
            throw new BusinessException(403, "只有商家可以分配骑手");
        }
        if (riderId == null) {
            throw new BusinessException("请选择骑手");
        }
        Order order = load(orderId);
        staff.assertStore(order.getStoreId());
        if ("PICKUP".equals(order.getDeliveryType())) {
            throw new BusinessException("到店自取订单不需要分配骑手");
        }
        require(order, OrderStatus.READY, "出餐完成后才能分配骑手");
        AdminUser rider = adminUserMapper.selectById(riderId);
        if (rider == null || rider.getStatus() == null || rider.getStatus() != 1) {
            throw new BusinessException("骑手不存在或已停用");
        }
        AdminRole role = adminRoleMapper.selectById(rider.getRoleId());
        if (role == null || !"RIDER".equals(role.getCode())) {
            throw new BusinessException("只能分配骑手账号");
        }
        if (rider.getWorkStatus() != null && !"ONLINE".equals(rider.getWorkStatus())) {
            throw new BusinessException("该骑手当前不在接单状态");
        }
        order.setRiderId(rider.getId());
        order.setStatus(OrderStatus.ASSIGNED.name());
        order.setAssignTime(LocalDateTime.now());
        touch(order);
        return detail(orderId);
    }

    @Transactional
    public OrderDetailVO riderAccept(Long orderId) {
        Order order = loadForRider(orderId);
        require(order, OrderStatus.ASSIGNED, "当前没有待接受的配送任务");
        order.setStatus(OrderStatus.WAIT_PICKUP.name());
        order.setRiderAcceptTime(LocalDateTime.now());
        touch(order);
        return detail(orderId);
    }

    @Transactional
    public OrderDetailVO riderPickup(Long orderId) {
        Order order = loadForRider(orderId);
        require(order, OrderStatus.WAIT_PICKUP, "接受任务后才能确认取餐");
        order.setStatus(OrderStatus.DELIVERING.name());
        order.setPickupTime(LocalDateTime.now());
        touch(order);
        return detail(orderId);
    }

    @Transactional
    public OrderDetailVO riderDeliver(Long orderId) {
        Order order = loadForRider(orderId);
        if (!OrderStatus.DELIVERING.name().equals(order.getStatus())) {
            throw new BusinessException("未取餐的订单不能直接确认送达");
        }
        if (order.getPickupTime() == null) {
            throw new BusinessException("未确认取餐的订单不能直接设置为配送完成");
        }
        order.setStatus(OrderStatus.DELIVERED.name());
        order.setDeliverTime(LocalDateTime.now());
        touch(order);
        return detail(orderId);
    }

    private StaffAccess.Staff requireKitchen() {
        StaffAccess.Staff staff = staffAccess.current();
        if (!staff.isPlatform() && !staff.isKitchen() && !staff.isMerchant()) {
            throw new BusinessException(403, "只有后厨可以更新出餐状态");
        }
        return staff;
    }

    private Order loadForRider(Long orderId) {
        StaffAccess.Staff staff = staffAccess.current();
        Order order = load(orderId);
        if (staff.isPlatform()) {
            return order;
        }
        if (!staff.isRider()) {
            throw new BusinessException(403, "只有骑手可以更新配送状态");
        }
        if (order.getRiderId() == null || !order.getRiderId().equals(staff.getUser().getId())) {
            throw new BusinessException(403, "只能处理分配给自己的配送任务");
        }
        return order;
    }

    private Order load(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (FROZEN.contains(order.getStatus())) {
            throw new BusinessException("订单当前状态不能继续履约");
        }
        return order;
    }

    private void require(Order order, OrderStatus expected, String message) {
        if (!expected.name().equals(order.getStatus())) {
            throw new BusinessException(message);
        }
    }

    private void touch(Order order) {
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    private OrderDetailVO detail(Long orderId) {
        return orderService.getDetail(null, orderId);
    }
}
