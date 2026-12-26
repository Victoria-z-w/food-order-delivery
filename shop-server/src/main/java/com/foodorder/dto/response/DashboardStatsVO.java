package com.foodorder.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 仪表盘统计数据
 */
@Data
@Builder
public class DashboardStatsVO {

    private Long todayOrders;
    private BigDecimal todayRevenue;
    private Long todayUsers;
    private Long pendingOrders;
    private Long totalProducts;
    private Long totalUsers;
    private List<DashboardChartVO.RecentOrderVO> recentOrders;
}
