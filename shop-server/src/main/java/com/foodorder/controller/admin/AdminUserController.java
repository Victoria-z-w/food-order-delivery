package com.foodorder.controller.admin;

import com.foodorder.common.PageResult;
import com.foodorder.common.Result;
import com.foodorder.dto.response.AdminUserVO;
import com.foodorder.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 管理后台用户接口
 */
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final DashboardService dashboardService;

    /**
     * 分页查询用户
     *
     * @param page    页码
     * @param size    每页数量
     * @param keyword 搜索关键词（昵称/手机号）
     * @return 分页用户列表
     */
    @GetMapping
    public Result<PageResult<AdminUserVO>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        return Result.success(dashboardService.pageUsers(page, size, keyword));
    }

    /**
     * 获取用户详情
     *
     * @param id 用户ID
     * @return 用户信息
     */
    @GetMapping("/{id}")
    public Result<AdminUserVO> detail(@PathVariable Long id) {
        return Result.success(dashboardService.getUser(id));
    }

    /**
     * 启用或禁用顾客账号
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        dashboardService.updateUserStatus(id, body.get("status"));
        return Result.success();
    }
}
