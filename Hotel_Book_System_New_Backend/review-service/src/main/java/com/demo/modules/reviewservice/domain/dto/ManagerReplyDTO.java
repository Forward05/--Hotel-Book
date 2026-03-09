package com.demo.modules.reviewservice.domain.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ManagerReplyDTO {
    private Long id;
    private Long reviewId;
    private String replyContent;
    private Integer replyType;
    private Long replyUserId;
    private String replyUserName;
    private LocalDateTime createTime;
}
