package com.demo.modules.reviewservice.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReviewItemVO {
    private Long id;
    private Integer score;                // 评分
    private String content;            // 评价内容
    private Long userId;               // 用户ID
    private LocalDateTime createTime;  // 评价时间
}