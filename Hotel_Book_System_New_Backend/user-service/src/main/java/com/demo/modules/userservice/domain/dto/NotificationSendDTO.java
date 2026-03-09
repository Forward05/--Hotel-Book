package com.demo.modules.userservice.domain.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class NotificationSendDTO {

    @NotBlank(message = "标题不能为空")
    @Size(max = 100, message = "标题长度不能超过100字符")
    private String title;

    @NotBlank(message = "内容不能为空")
    @Size(max = 500, message = "内容长度不能超过500字符")
    private String content;

    @NotNull(message = "消息类型不能为空")
    private Byte type;

    @NotBlank(message = "接收范围不能为空")
    private String targetType; // ALL, HOTEL_MANAGERS, USERS, HOTEL_USERS, SPECIFIC

    private List<Long> userIds; // 当targetType为SPECIFIC时必填

    private Integer priority = 0; // 优先级：0-普通，1-紧急

    @Data
    public static class SendRequest {
        @Valid
        private NotificationSendDTO notification;
    }
}