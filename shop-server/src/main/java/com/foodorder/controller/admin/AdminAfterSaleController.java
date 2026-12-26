package com.foodorder.controller.admin;

import com.foodorder.common.Result;
import com.foodorder.entity.OrderReview;
import com.foodorder.entity.RefundRequest;
import com.foodorder.service.RefundService;
import com.foodorder.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 退款审核与评价查看。
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminAfterSaleController {

    private final RefundService refundService;
    private final ReviewService reviewService;

    @GetMapping("/refunds")
    public Result<List<RefundRequest>> refunds(
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false) String status) {
        return Result.success(refundService.list(storeId, status));
    }

    @PostMapping("/refunds/{id}/approve")
    public Result<RefundRequest> approve(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        String opinion = body == null ? "同意退款" : body.getOrDefault("opinion", "同意退款");
        return Result.success(refundService.merchantDecide(id, true, opinion));
    }

    @PostMapping("/refunds/{id}/reject")
    public Result<RefundRequest> reject(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return Result.success(refundService.merchantDecide(id, false, body.get("opinion")));
    }

    @PostMapping("/refunds/{id}/platform")
    public Result<RefundRequest> platform(@PathVariable Long id, @RequestBody Map<String, String> body) {
        boolean approve = "APPROVE".equalsIgnoreCase(body.get("decision"));
        return Result.success(refundService.platformDecide(id, approve, body.get("opinion")));
    }

    @GetMapping("/reviews")
    public Result<List<OrderReview>> reviews(@RequestParam(required = false) Long storeId) {
        return Result.success(reviewService.listForStaff(storeId));
    }

    @GetMapping("/reviews/summary")
    public Result<Map<String, Object>> summary(@RequestParam Long storeId) {
        return Result.success(reviewService.storeSummary(storeId));
    }
}
