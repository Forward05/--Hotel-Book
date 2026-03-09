package com.demo.modules.userservice.domain.dto;

import lombok.Data;

/**
 * 登录请求VO
 */
@Data
public class LoginDTO {

    /**
     * 用户名或手机号
     */
    private String username;

    /**
     * 密码
     */
    private String password;

    /**
     * 验证码
     */
    private String captcha;

    /**
     * 验证码键（通常为手机号或邮箱）
     */
    private String captchaKey;
}
