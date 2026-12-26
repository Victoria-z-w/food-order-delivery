package com.foodorder.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 订单评价。一笔已完成订单只能评价一次。
 */
@Data
@TableName("order_reviews")
public class OrderReview {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long userId;
    private Long storeId;
    private Integer productScore;
    private Integer storeScore;
    private String content;
    private LocalDateTime createdAt;
}
