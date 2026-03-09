package com.demo.modules.commonapi.dto;

import lombok.Data;

import java.util.List;

@Data
public class OrderSummaryDTO {
    // --- 今日实时统计 ---
    private Integer todayOrderCount;    // 今日新订单数
    private Double todayRevenue;       // 今日营收金额(已支付)
    private Integer pendingPayCount;    // 待支付订单
    private Integer pendingCheckInCount; // 今日待入住人数
    
    // --- 趋势数据 (用于折线图) ---
    private List<DailyRevenueDTO> lastSevenDaysRevenue;
}