package com.foodorder.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠券
 */
@Data
@TableName("coupons")
public class Coupon {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private BigDecimal discountAmount;
    private BigDecimal minimumAmount;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    /** 1-启用 0-禁用 */
    private Integer status;
    private Integer totalCount;
    private Integer receivedCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
