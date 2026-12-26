package com.foodorder.common;

/**
 * 订单状态
 */
public enum OrderStatus {
    /** 待付款 */
    PENDING_PAYMENT,
    /** 已支付，待商家接单 */
    PAID,
    /** 商家拒单 */
    REJECTED,
    /** 商家已接单，待制作 */
    ACCEPTED,
    /** 制作中 */
    PREPARING,
    /** 已出餐，待分配骑手 */
    READY,
    /** 已分配骑手，待骑手接单 */
    ASSIGNED,
    /** 骑手已接单，待取餐 */
    WAIT_PICKUP,
    /** 配送中 */
    DELIVERING,
    /** 骑手已送达，待顾客确认 */
    DELIVERED,
    /** 顾客已确认收餐 */
    COMPLETED,
    CANCELLED,
    /** 退款审核中，履约流程暂停 */
    REFUNDING,
    REFUNDED
}
