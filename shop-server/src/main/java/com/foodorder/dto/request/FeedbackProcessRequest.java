package com.foodorder.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 处理意见反馈
 */
@Data
public class FeedbackProcessRequest {

    @NotBlank(message = "状态不能为空")
    private String status;

    @Size(max = 500, message = "备注过长")
    private String adminReply;
}
