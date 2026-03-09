package com.demo.modules.commonapi.dto;

import lombok.Data;
import java.io.Serializable;

/**
 * 酒店管理员创建传输对象
 * 用于 Hotel Service 审核通过后，通知 User Service 创建账号
 */
@Data
public class ManagerCreateDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 新生成的酒店ID（租户关联核心）
     */
    private Long hotelId;

    /**
     * 联系电话（将作为生成账号的后缀或绑定手机）
     */
    private String phone;

    /**
     * 申请人（自然人）的用户ID
     * 用于在账号创建成功后，给该用户发送站内信通知
     */
    private Long applyUserId;
}
