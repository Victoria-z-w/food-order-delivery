package com.foodorder.common;

/**
 * 订单状态
 */
public enum OrderStatus {
    PENDING_PAYMENT,
    PAID,
    ACCEPTED,
    PREPARING,
    DELIVERING,
    COMPLETED,
    CANCELLED,
    REFUNDED
}
