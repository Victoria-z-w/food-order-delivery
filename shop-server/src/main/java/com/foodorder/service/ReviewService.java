package com.foodorder.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.foodorder.common.BusinessException;
import com.foodorder.common.OrderStatus;
import com.foodorder.entity.Order;
import com.foodorder.entity.OrderReview;
import com.foodorder.mapper.OrderMapper;
import com.foodorder.mapper.OrderReviewMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 订单评价。评分 1～5，一单一评，平均分按已有评价计算。
 */
@Service
@RequiredArgsConstructor
public class ReviewService {

    private final OrderReviewMapper orderReviewMapper;
    private final OrderMapper orderMapper;
    private final StaffAccess staffAccess;

    @Transactional
    public OrderReview create(Long userId, Long orderId, Integer productScore, Integer storeScore, String content) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException("订单不存在");
        }
        if (!OrderStatus.COMPLETED.name().equals(order.getStatus())) {
            throw new BusinessException("确认收餐后才能评价");
        }
        Long exists = orderReviewMapper.selectCount(new LambdaQueryWrapper<OrderReview>()
                .eq(OrderReview::getOrderId, orderId));
        if (exists != null && exists > 0) {
            throw new BusinessException("每笔完成的订单只能评价一次");
        }
        checkScore(productScore, "商品评分");
        checkScore(storeScore, "商家评分");
        OrderReview review = new OrderReview();
        review.setOrderId(orderId);
        review.setUserId(userId);
        review.setStoreId(order.getStoreId());
        review.setProductScore(productScore);
        review.setStoreScore(storeScore);
        review.setContent(content == null ? "" : content.trim());
        review.setCreatedAt(LocalDateTime.now());
        orderReviewMapper.insert(review);
        return review;
    }

    public List<OrderReview> listMine(Long userId) {
        return orderReviewMapper.selectList(new LambdaQueryWrapper<OrderReview>()
                .eq(OrderReview::getUserId, userId)
                .orderByDesc(OrderReview::getCreatedAt));
    }

    public List<OrderReview> listForStaff(Long storeId) {
        StaffAccess.Staff staff = staffAccess.current();
        if (staff.isRider() || staff.isKitchen()) {
            throw new BusinessException(403, "无权查看评价");
        }
        LambdaQueryWrapper<OrderReview> wrapper = new LambdaQueryWrapper<OrderReview>()
                .orderByDesc(OrderReview::getCreatedAt);
        Long bound = staff.boundStoreId();
        if (bound != null) {
            wrapper.eq(OrderReview::getStoreId, bound);
        } else if (storeId != null) {
            wrapper.eq(OrderReview::getStoreId, storeId);
        }
        return orderReviewMapper.selectList(wrapper);
    }

    public Map<String, Object> storeSummary(Long storeId) {
        List<OrderReview> reviews = orderReviewMapper.selectList(new LambdaQueryWrapper<OrderReview>()
                .eq(OrderReview::getStoreId, storeId));
        return average(reviews);
    }

    public OrderReview findByOrder(Long orderId) {
        return orderReviewMapper.selectOne(new LambdaQueryWrapper<OrderReview>()
                .eq(OrderReview::getOrderId, orderId)
                .last("limit 1"));
    }

    private Map<String, Object> average(List<OrderReview> reviews) {
        Map<String, Object> map = new HashMap<>();
        map.put("count", reviews.size());
        if (reviews.isEmpty()) {
            map.put("productScore", BigDecimal.ZERO);
            map.put("storeScore", BigDecimal.ZERO);
            return map;
        }
        double product = reviews.stream().mapToInt(OrderReview::getProductScore).average().orElse(0);
        double store = reviews.stream().mapToInt(OrderReview::getStoreScore).average().orElse(0);
        map.put("productScore", BigDecimal.valueOf(product).setScale(1, RoundingMode.HALF_UP));
        map.put("storeScore", BigDecimal.valueOf(store).setScale(1, RoundingMode.HALF_UP));
        return map;
    }

    private void checkScore(Integer score, String label) {
        if (score == null || score < 1 || score > 5) {
            throw new BusinessException(label + "必须是 1～5 分");
        }
    }
}
