package com.foodorder.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 创建订单请求
 */
@Data
public class CreateOrderRequest {

    @NotNull(message = "门店ID不能为空")
    private Long storeId;
    @NotBlank(message = "配送方式不能为空")
    private String deliveryType;
    private Long addressId;
    private Long userCouponId;
    private String remark;
    private List<OrderItemRequest> items;

    @Data
    public static class OrderItemRequest {
        @NotNull
        private Long productId;
        private Long skuId;
        @NotNull
        private Integer quantity;
    }
}
