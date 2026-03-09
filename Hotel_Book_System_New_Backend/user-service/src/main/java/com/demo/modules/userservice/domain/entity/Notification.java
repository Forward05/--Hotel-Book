package com.demo.modules.userservice.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("notification")
public class Notification {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;        // 接收通知的用户ID

    private Long senderId;      // 新增：发送者用户ID（可为null，系统发送时为null）

    private String senderRole;  // 新增：发送者角色（ADMIN/HOTEL_MANAGER，系统发送时为SYSTEM）

    private String title;       // 通知标题

    private String content;     // 通知内容

    /**
     * 通知类型：1-系统通知，2-平台公告，3-审核结果，4-紧急通知，5-酒店通知，6-订单通知，7-服务提醒
     * ADMIN可发1-4，HOTEL_MANAGER可发5-7
     */
    private Byte type;

    /**
     * 通知状态：0-未读，1-已读，2-已删除
     */
    private Byte status;

    /**
     * 优先级：0-普通，1-紧急
     */
    private Byte priority;

    private LocalDateTime sendTime;

    private LocalDateTime readTime; // 新增：阅读时间

    @TableField(fill = FieldFill.INSERT) // 自动填充创建时间
    private LocalDateTime createTime;
}