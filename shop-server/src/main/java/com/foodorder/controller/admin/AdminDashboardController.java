package com.foodorder.controller.admin;

import com.foodorder.common.Result;
import com.foodorder.dto.response.DashboardChartVO;
import com.foodorder.dto.response.DashboardStatsVO;
import com.foodorder.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理后台仪表盘接口
 */
@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final DashboardService dashboardService;

    /**
     * 获取数据概览统计
     *
     * @return 今日订单、营业额、用户数、待处理订单等
     */
    @GetMapping("/stats")
    public Result<DashboardStatsVO> stats() {
        return Result.success(dashboardService.getStats());
    }

    /**
     * 获取图表数据（营业额趋势、订单状态分布、热销商品、最新订单）
     *
     * @param days 近N天营业额，默认7
     */
    @GetMapping("/charts")
    public Result<DashboardChartVO> charts(@org.springframework.web.bind.annotation.RequestParam(defaultValue = "7") int days) {
        return Result.success(dashboardService.getCharts(days));
    }
}
