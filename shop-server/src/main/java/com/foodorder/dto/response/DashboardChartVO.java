package com.foodorder.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 仪表盘图表数据
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardChartVO {

    private List<String> dates;
    private List<BigDecimal> revenues;
    private Map<String, Long> orderStatusDistribution;
    private List<HotProductVO> hotProducts;
    private List<RecentOrderVO> recentOrders;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HotProductVO {
        private Long id;
        private String name;
        private String image;
        private Integer monthlySales;
        private BigDecimal price;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecentOrderVO {
        private Long id;
        private String orderNo;
        private BigDecimal payAmount;
        private String status;
        private String createdAt;
        private String updatedAt;
        private String customerName;
    }
}
