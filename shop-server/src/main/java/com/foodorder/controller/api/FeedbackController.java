package com.foodorder.controller.api;

import com.foodorder.common.Result;
import com.foodorder.dto.request.FeedbackSubmitRequest;
import com.foodorder.entity.Feedback;
import com.foodorder.service.FeedbackService;
import com.foodorder.util.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 小程序意见反馈
 */
@RestController
@RequestMapping("/api/feedback")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackService feedbackService;

    /**
     * 提交意见反馈
     */
    @PostMapping
    public Result<Feedback> submit(@Valid @RequestBody FeedbackSubmitRequest request) {
        return Result.success(feedbackService.submit(SecurityUtils.getCurrentUserId(), request));
    }
}
