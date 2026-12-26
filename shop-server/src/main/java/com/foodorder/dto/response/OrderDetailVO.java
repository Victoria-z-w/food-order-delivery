package com.foodorder.dto.response;

import com.foodorder.entity.OrderItem;
import com.foodorder.entity.OrderReview;
import com.foodorder.entity.RefundRequest;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单详情响应
 */
@Data
public class OrderDetailVO {

    private Long id;
    private String orderNo;
    private Long storeId;
    private String storeName;
    private String status;
    private String payStatus;
    private String deliveryType;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal deliveryFee;
    private BigDecimal packingFee;
    private BigDecimal payAmount;
    private String remark;
    private String contactName;
    private String contactPhone;
    private String deliveryAddress;
    private String rejectReason;
    private String kitchenIssue;
    private Long riderId;
    private String riderName;
    private LocalDateTime cookStartAt;
    private LocalDateTime cookFinishAt;
    private LocalDateTime assignTime;
    private LocalDateTime riderAcceptTime;
    private LocalDateTime pickupTime;
    private LocalDateTime deliverTime;
    private LocalDateTime completeTime;
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;
    private List<OrderItem> items;
    private RefundRequest refund;
    private OrderReview review;
}
