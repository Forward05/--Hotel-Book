package com.demo.modules.reviewservice.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("review_reply")
public class ReviewReply {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long reviewId;
    private String replyContent;
    private Integer replyType;
    private Long replyUserId;

    // 非数据库字段
    @TableField(exist = false)
    private String replyUserName;

    @TableField(exist = false)
    private String replyUserAvatar;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}