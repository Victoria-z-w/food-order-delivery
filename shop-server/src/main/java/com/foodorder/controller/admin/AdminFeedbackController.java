package com.foodorder.controller.admin;

import com.foodorder.common.PageResult;
import com.foodorder.common.Result;
import com.foodorder.dto.request.FeedbackProcessRequest;
import com.foodorder.dto.response.FeedbackVO;
import com.foodorder.service.FeedbackService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理后台意见反馈
 */
@RestController
@RequestMapping("/api/admin/feedbacks")
@RequiredArgsConstructor
public class AdminFeedbackController {

    private final FeedbackService feedbackService;

    @GetMapping
    public Result<PageResult<FeedbackVO>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        return Result.success(feedbackService.pageFeedbacks(page, size, status, keyword));
    }

    @PutMapping("/{id}")
    public Result<Void> process(@PathVariable Long id, @Valid @RequestBody FeedbackProcessRequest request) {
        feedbackService.process(id, request);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        feedbackService.delete(id);
        return Result.success();
    }
}
