package com.foodorder.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 意见反馈（含用户信息）
 */
@Data
public class FeedbackVO {

    private Long id;
    private Long userId;
    private String userNickname;
    private String userPhone;
    private Long productId;
    private String productName;
    private String content;
    private String contact;
    private String status;
    private String adminReply;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
