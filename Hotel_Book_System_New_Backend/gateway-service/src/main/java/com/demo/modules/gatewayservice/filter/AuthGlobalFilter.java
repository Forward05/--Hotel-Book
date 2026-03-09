package com.demo.modules.gatewayservice.filter;

import com.demo.modules.commoncore.utils.JwtUtil;
import com.demo.modules.gatewayservice.config.AuthProperties;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;


@Slf4j
@Component
public class AuthGlobalFilter implements GlobalFilter, Ordered {
    private final AntPathMatcher antPathMatcher = new AntPathMatcher();

    @Autowired
    private JwtUtil jwtTokenProvider;

    @Autowired
    private AuthProperties authProperties;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().toString();

        // 1. 白名单逻辑：匹配成功直接放行
        if (isExclude(path) || path.startsWith("/ws/")) {
            return chain.filter(exchange);
        }

        // 2. 提取并校验 Authorization Header
        String authHeader = request.getHeaders().getFirst("Authorization");
        System.out.println(authHeader);
        if (!StringUtils.hasText(authHeader) || !authHeader.startsWith("Bearer ")) {
            log.warn("请求路径: {}, 缺失或非法的 Authorization 头", path);
            return onError(exchange, HttpStatus.UNAUTHORIZED);
        }

        String token = authHeader.substring(7);
        System.out.println(token);
        // 3. 校验与解析 Token
        try {
            Claims claims = jwtTokenProvider.getClaimsFromToken(token);

            if (claims == null) {
                return onError(exchange, HttpStatus.UNAUTHORIZED);
            }

            String username = claims.getSubject();
            Object userIdObj = claims.get("userId"); // 从载荷中取 userId
            Object hotelIdObj = claims.get("hotelId");
            String hotelIdStr = (hotelIdObj != null) ? hotelIdObj.toString() : "-1"; // 默认 -1

            if (!StringUtils.hasText(username) || userIdObj == null) {
                return onError(exchange, HttpStatus.UNAUTHORIZED);
            }

            // 4. 下游透传：将用户信息注入 Header，供后端微服务直接使用
            ServerHttpRequest mutableRequest = exchange.getRequest().mutate()
                    .header("User-Id", userIdObj.toString())
                    .header("Username", username)
                    .header("hotel-id", hotelIdStr) // 必须透传！
                    // 安全起见，抹除传递到后端的原始 Token（可选，视后端是否还需要 Token 决定）
                    // .removeHeader("Authorization")
                    .build();

            log.info("用户认证通过: username={}, userId={}", username, userIdObj);
            return chain.filter(exchange.mutate().request(mutableRequest).build());

        } catch (Exception e) {
            log.error("Token 校验异常: {}", e.getMessage());
            return onError(exchange, HttpStatus.UNAUTHORIZED);
        }
    }

    @Override
    public int getOrder() {
        return -100;
    }

    boolean isExclude(String path) {
        for (String pathPattern : authProperties.getExcludePaths()) {
            if (antPathMatcher.match(pathPattern, path)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 错误处理：直接结束请求并返回状态码
     *
     * @param exchange 服务交换机
     * @param status   HTTP 状态码（如 UNAUTHORIZED 401）
     * @return 响应式的结束信号
     */
    private Mono<Void> onError(ServerWebExchange exchange, HttpStatus status) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        return response.setComplete(); // 仅仅结束请求并返回状态码
    }

}
