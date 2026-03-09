package com.demo.modules.orderservice.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
public class HotelDashboardVO {
    // 1. 今日实时快照 (指标卡片)
    private TodaySnapshot snapshot;

    // 2. 趋势分析 (折线图数据)
    private List<ChartData> revenueTrend;

    // 3. 房型分布 (饼图数据)
    private List<ChartData> roomTypeDist;

    @Data
    public static class TodaySnapshot {
        private Double todayRevenue;    // 今日总营收
        private Integer todayOrders;    // 今日新订单
        private Integer todayCheckIn;   // 今日入住量
        private Double occupancyRate;   // 实时出租率
    }

    @Data
    @AllArgsConstructor
    public static class ChartData {
        private String name;  // 对应 x 轴或饼图项名称
        private Object value; // 对应数值
    }
}
