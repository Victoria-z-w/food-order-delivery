package com.foodorder.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("point_records")
public class PointRecord {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String type;
    private Integer points;
    private Integer beforePoints;
    private Integer afterPoints;
    private Long businessId;
    private String remark;
    private LocalDateTime createdAt;
}
