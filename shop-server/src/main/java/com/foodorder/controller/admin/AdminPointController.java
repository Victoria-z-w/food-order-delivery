package com.foodorder.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.foodorder.common.PageResult;
import com.foodorder.common.Result;
import com.foodorder.dto.request.PointAdjustRequest;
import com.foodorder.dto.response.PointsSummaryVO;
import com.foodorder.entity.PointProduct;
import com.foodorder.dto.response.PointRecordAdminVO;
import com.foodorder.entity.PointRule;
import com.foodorder.entity.UserPoints;
import com.foodorder.mapper.PointProductMapper;
import com.foodorder.mapper.PointRuleMapper;
import com.foodorder.service.PointService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/admin/points")
@RequiredArgsConstructor
public class AdminPointController {

    private final PointRuleMapper pointRuleMapper;
    private final PointProductMapper pointProductMapper;
    private final PointService pointService;

    @GetMapping("/rules")
    public Result<List<PointRule>> listRules() {
        return Result.success(pointRuleMapper.selectList(
                new LambdaQueryWrapper<PointRule>().orderByAsc(PointRule::getId)));
    }

    @PutMapping("/rules/{id}")
    public Result<Void> updateRule(@PathVariable Long id, @RequestBody PointRule body) {
        PointRule rule = pointRuleMapper.selectById(id);
        if (rule == null) {
            return Result.fail("规则不存在");
        }
        if (body.getRuleName() != null) {
            rule.setRuleName(body.getRuleName());
        }
        if (body.getRuleValue() != null) {
            rule.setRuleValue(body.getRuleValue());
        }
        if (body.getStatus() != null) {
            rule.setStatus(body.getStatus());
        }
        rule.setUpdatedAt(LocalDateTime.now());
        pointRuleMapper.updateById(rule);
        return Result.success();
    }

    @GetMapping("/products")
    public Result<List<PointProduct>> listProducts() {
        return Result.success(pointProductMapper.selectList(
                new LambdaQueryWrapper<PointProduct>().orderByDesc(PointProduct::getCreatedAt)));
    }

    @PostMapping("/products")
    public Result<PointProduct> createProduct(@RequestBody PointProduct product) {
        product.setId(null);
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());
        pointProductMapper.insert(product);
        return Result.success(product);
    }

    @PutMapping("/products/{id}")
    public Result<Void> updateProduct(@PathVariable Long id, @RequestBody PointProduct body) {
        body.setId(id);
        body.setUpdatedAt(LocalDateTime.now());
        pointProductMapper.updateById(body);
        return Result.success();
    }

    @DeleteMapping("/products/{id}")
    public Result<Void> deleteProduct(@PathVariable Long id) {
        pointProductMapper.deleteById(id);
        return Result.success();
    }

    @GetMapping("/records")
    public Result<PageResult<PointRecordAdminVO>> pageRecords(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type) {
        return Result.success(pointService.pageAdminRecords(page, size, keyword, type));
    }

    @GetMapping("/users/{userId}")
    public Result<PointsSummaryVO> userPoints(@PathVariable Long userId) {
        pointService.getOrCreateAccount(userId);
        return Result.success(pointService.getSummary(userId));
    }

    @PostMapping("/users/{userId}/add")
    public Result<Void> addUserPoints(@PathVariable Long userId, @Valid @RequestBody PointAdjustRequest request) {
        pointService.adminAddPoints(userId, request);
        return Result.success();
    }

    @PostMapping("/users/{userId}/reduce")
    public Result<Void> reduceUserPoints(@PathVariable Long userId, @Valid @RequestBody PointAdjustRequest request) {
        pointService.adminDeductPoints(userId, request);
        return Result.success();
    }
}
