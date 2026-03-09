package com.demo.modules.commonapi.dto;

import lombok.Data;

@Data
public class ReviewStatsDTO {
    private Long hotelId;
    private Integer reviewCount;      // 总评价数
    private Double avgScore;          // 平均分
    private Integer fiveStarCount;    // 5分数量
    private Integer fourStarCount;    // 4分数量
    private Integer threeStarCount;   // 3分数量
    private Integer twoStarCount;     // 2分数量
    private Integer oneStarCount;     // 1分数量
}