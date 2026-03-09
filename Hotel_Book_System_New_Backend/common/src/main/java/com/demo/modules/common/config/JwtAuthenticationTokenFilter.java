package com.demo.modules.common.config;

import com.demo.modules.commoncore.utils.JwtUtil;
import com.demo.modules.commoncore.utils.UserContext;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
@Order(-101)
public class JwtAuthenticationTokenFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        // 1. 优先检查你的内部标识
        String fromSource = request.getHeader("from-source");
        String innerUserId = request.getHeader("User-Id");
        String headerToken = request.getHeader("Authorization");

        if ("internal".equals(fromSource) || (StringUtils.hasText(innerUserId) && !StringUtils.hasText(headerToken))) {
            log.info(">>>> 检测到 Feign 内部调用，标识: {}, UserId: {}", fromSource, innerUserId);

            // 解析基础信息
            Long userId = StringUtils.hasText(innerUserId) ? Long.valueOf(innerUserId) : -1L;
            String hotelIdStr = request.getHeader("hotel-id");
            Long hotelId = StringUtils.hasText(hotelIdStr) ? Long.valueOf(hotelIdStr) : -1L;

            // 设置上下文（供 MyBatis-Plus 拦截器使用）
            UserContext.setUserId(userId);
            UserContext.setHotelId(hotelId);

            // 填充 Security 认证对象（供 SecurityConfig 放行使用）
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken("INTERNAL_SERVICE", null, new ArrayList<>());
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // 内部调用直接跳过 JWT 解析逻辑
            filterChain.doFilter(request, response);
            return;
        }


        String path = request.getRequestURI();
        // 放行白名单
        if (path.startsWith("/user/login") || path.startsWith("/user/register") || path.contains("/captcha/generate")) {
            filterChain.doFilter(request, response);
            return;
        }
        log.info("JWT Filter 正在处理请求: {}", request.getRequestURI());

        log.info("接收到的 Authorization Header: {}", headerToken);

        if (!StringUtils.hasText(headerToken) || !headerToken.startsWith("Bearer ")) {

            if (StringUtils.hasText(innerUserId)) {
                log.info("检测到内部调用，手动构建身份: UserId={}", innerUserId);
                // 1. 设置上下文
                Long userId = Long.valueOf(innerUserId);
                String hotelIdStr = request.getHeader("hotel-id");
                Long hotelId = StringUtils.hasText(hotelIdStr) ? Long.valueOf(hotelIdStr) : null;

                UserContext.setUserId(userId);
                UserContext.setHotelId(hotelId);

                // 2. 填充 Security 认证对象
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken("INTERNAL_SERVICE", null, new ArrayList<>());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
            filterChain.doFilter(request, response);
            return;
        }


        String token = headerToken.substring(7).trim();
        try {
            Claims claims = jwtUtil.getClaimsFromToken(token);

            if (claims != null) {
                String username = claims.getSubject();
                Long userId = claims.get("userId", Long.class);
                Object hotelIdObj = claims.get("hotelId");
                Long hotelId = hotelIdObj != null ? Long.valueOf(hotelIdObj.toString()) : null;

                List<String> roles = (List<String>) claims.get("role");
                List<String> permissions = (List<String>) claims.get("permissions");
                List<SimpleGrantedAuthority> authorities = new ArrayList<>();

                if (roles != null) {
                    roles.forEach(role -> authorities.add(new SimpleGrantedAuthority("ROLE_" + role)));
                }
                if (permissions != null) {
                    permissions.forEach(perm -> authorities.add(new SimpleGrantedAuthority(perm)));
                }

                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    UserContext.setHotelId(hotelId);
                    UserContext.setUserId(userId);

                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(username, null, authorities);
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    SecurityContextHolder.getContext().setAuthentication(authentication);

                    request.setAttribute("CURRENT_USER_HOTEL_ID", hotelId);
                    request.setAttribute("CURRENT_USER_ROLES", roles);
                    request.setAttribute("CURRENT_USER_ID", userId);
                }
            }
            filterChain.doFilter(request, response);

        } catch (Exception e) {
            log.error("JWT校验失败! 原始Token: [ {} ]", token.length() > 20 ? token.substring(0, 20) : token);
            log.error("解析异常原因: ", e);

            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"code\":401, \"msg\":\"身份验证失效，请重新登录\"}");
        }
    }
}
