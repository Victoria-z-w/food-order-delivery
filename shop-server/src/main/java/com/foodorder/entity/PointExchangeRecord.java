package com.foodorder.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("point_exchange_records")
public class PointExchangeRecord {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long pointProductId;
    private Integer consumePoints;
    private String status;
    private LocalDateTime createdAt;
}
