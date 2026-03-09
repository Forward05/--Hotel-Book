package com.demo.modules.commoncore.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * JWT配置类
 */
@Configuration
@ConfigurationProperties(prefix = "jwt")
@Data
public class JwtConfig {
    /**
     * JWT密钥
     */
    private String secret = "5nXhOMbPOntXoqlr2lG7FUM9Vj5qE8Tf9cW8dD7nN3k";

    /**
     * 访问令牌过期时间(毫秒)
     */
    private long accessTokenExpiration = 86400000;

    /**
     * 刷新令牌过期时间(毫秒)
     */
    private long refreshTokenExpiration = 2592000000L; // 30天

    /**
     * 令牌前缀
     */
    private String tokenPrefix = "Bearer ";

    /**
     * 认证头名称
     */
    private String headerString = "Authorization";
}
