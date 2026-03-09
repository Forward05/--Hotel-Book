package com.demo.modules.userservice.domain.dto;


import lombok.Data;

/**
 * 注册请求VO
 */
@Data
public class RegisterDTO {

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码
     */
    private String password;

    /**
     * 确认密码
     */
    private String rePassword;


    /**
     * 验证码
     */
    private String captcha;

    /**
     * 验证码键（通常为手机号或邮箱）
     */
    private String captchaKey;



}

