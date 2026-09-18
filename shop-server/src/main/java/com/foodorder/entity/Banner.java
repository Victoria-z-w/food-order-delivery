package com.foodorder.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 首页 Banner
 */
@Data
@TableName("banners")
public class Banner {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String image;
    private String title;
    /** product, activity, menu */
    private String linkType;
    private Long linkId;
    private Integer sort;
    /** 1-启用 0-禁用 */
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
