package com.foodorder.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PointRecordAdminVO {

    private Long id;
    private Long userId;
    private String userNickname;
    private String userPhone;
    private String type;
    private Integer points;
    private Integer beforePoints;
    private Integer afterPoints;
    private Long businessId;
    private String remark;
    private LocalDateTime createdAt;
}
