package com.demo.modules.orderservice.config;

import com.demo.modules.common.config.JwtAuthenticationTokenFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. 关闭 CSRF（跨站请求伪造）保护，否则 POST 请求会被拦截
                .csrf(csrf -> csrf.disable())
                // 2. 允许所有请求访问，因为安全验证已经在网关做过了
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()
                )
                // 3. 禁用默认的表单登录页面
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable());

        return http.build();
    }
}
