package com.foodorder.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("point_rules")
public class PointRule {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String ruleType;
    private String ruleName;
    private BigDecimal ruleValue;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
