package com.foodorder.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单
 */
@Data
@TableName("orders")
public class Order {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long userId;
    private Long storeId;
    private String status;
    /** UNPAID / PAID / REFUNDED */
    private String payStatus;
    private String deliveryType;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal deliveryFee;
    private BigDecimal packingFee;
    private BigDecimal payAmount;
    private Long addressId;
    private Long userCouponId;
    private String remark;
    private String contactName;
    private String contactPhone;
    private String deliveryAddress;
    private String rejectReason;
    private String kitchenIssue;
    private Long riderId;
    private LocalDateTime cookStartAt;
    private LocalDateTime cookFinishAt;
    private LocalDateTime assignTime;
    private LocalDateTime riderAcceptTime;
    private LocalDateTime pickupTime;
    private LocalDateTime deliverTime;
    private LocalDateTime completeTime;
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;
    private LocalDateTime updatedAt;
}
