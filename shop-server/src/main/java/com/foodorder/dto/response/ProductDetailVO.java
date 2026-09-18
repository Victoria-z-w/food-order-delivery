package com.foodorder.dto.response;

import com.foodorder.entity.ProductSku;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商品详情响应
 */
@Data
public class ProductDetailVO {

    private Long id;
    private Long categoryId;
    private Long storeId;
    private String name;
    private String description;
    private String image;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer monthlySales;
    private Integer stock;
    private Integer status;
    private String tags;
    private List<ProductSku> skus;
    private Boolean favorited;
}
