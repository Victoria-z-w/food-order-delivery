package com.foodorder.controller.api;

import com.foodorder.common.Result;
import com.foodorder.dto.response.PointsSummaryVO;
import com.foodorder.entity.PointExchangeRecord;
import com.foodorder.entity.PointProduct;
import com.foodorder.entity.PointRecord;
import com.foodorder.service.PointService;
import com.foodorder.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/points")
@RequiredArgsConstructor
public class PointApiController {

    private final PointService pointService;

    @GetMapping
    public Result<PointsSummaryVO> summary() {
        return Result.success(pointService.getSummary(SecurityUtils.getCurrentUserId()));
    }

    @GetMapping("/records")
    public Result<List<PointRecord>> records(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.success(pointService.listUserRecords(SecurityUtils.getCurrentUserId(), page, size));
    }

    @GetMapping("/products")
    public Result<List<PointProduct>> products() {
        return Result.success(pointService.listMallProducts());
    }

    @PostMapping("/exchange/{id}")
    public Result<PointExchangeRecord> exchange(@PathVariable Long id) {
        return Result.success(pointService.exchange(SecurityUtils.getCurrentUserId(), id));
    }
}
