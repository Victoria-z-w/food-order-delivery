package com.foodorder.dto.response;

import com.foodorder.entity.OrderItem;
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
    private String deliveryType;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal deliveryFee;
    private BigDecimal packingFee;
    private BigDecimal payAmount;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;
    private List<OrderItem> items;
}
