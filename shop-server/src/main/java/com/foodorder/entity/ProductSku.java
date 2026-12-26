package com.foodorder.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品 SKU 规格
 */
@Data
@TableName("product_skus")
public class ProductSku {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long productId;
    private String skuName;
    private String skuValues;
    private BigDecimal price;
    /** 相对商品基础价的调整金额，实际单价 = 基础价 + 调整金额 */
    private BigDecimal priceDelta;
    /** 1-默认规格 */
    private Integer isDefault;
    private Integer stock;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
