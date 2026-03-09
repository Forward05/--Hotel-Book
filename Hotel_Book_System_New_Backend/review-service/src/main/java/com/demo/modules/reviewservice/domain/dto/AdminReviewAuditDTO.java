package com.demo.modules.reviewservice.domain.dto;

import lombok.Data;

@Data
public class AdminReviewAuditDTO {
    private Long reviewId;
    private Integer status; // 1:通过, 2:屏蔽
}