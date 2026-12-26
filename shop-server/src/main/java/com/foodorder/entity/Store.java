package com.foodorder.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 门店
 */
@Data
@TableName("stores")
public class Store {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String address;
    private String province;
    private String phone;
    private String intro;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String businessHours;
    /** 1-营业中 0-休息中 */
    private Integer status;
    private String city;
    private String district;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
