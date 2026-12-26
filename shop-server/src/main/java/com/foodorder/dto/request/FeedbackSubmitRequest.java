package com.foodorder.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 提交意见反馈
 */
@Data
public class FeedbackSubmitRequest {

    @NotBlank(message = "反馈内容不能为空")
    @Size(min = 5, max = 500, message = "反馈内容长度为5-500字")
    private String content;

    @Size(max = 100, message = "联系方式过长")
    private String contact;

    /** 从商品页进入时带上，便于后台知道反馈的是哪件商品 */
    private Long productId;
}
