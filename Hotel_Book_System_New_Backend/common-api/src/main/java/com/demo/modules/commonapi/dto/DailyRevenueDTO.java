package com.demo.modules.commonapi.dto;

import lombok.Data;

@Data
public class DailyRevenueDTO {
    private String date;      // 日期 (yyyy-MM-dd)
    private Double amount;    // 金额
}