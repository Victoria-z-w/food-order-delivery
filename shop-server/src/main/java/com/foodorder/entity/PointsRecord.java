package com.foodorder.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 积分记录
 */
@Data
@TableName("points_records")
public class PointsRecord {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Integer points;
    /** EARN, SPEND, EXCHANGE */
    private String type;
    private String description;
    private LocalDateTime createdAt;
}
