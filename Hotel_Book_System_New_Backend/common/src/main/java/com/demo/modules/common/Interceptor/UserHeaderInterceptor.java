package com.demo.modules.common.Interceptor;

import com.demo.modules.commoncore.utils.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

@Slf4j
@Component
public class UserHeaderInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 1. 获取请求头
        String userId = request.getHeader("User-Id");
        String hotelId = request.getHeader("hotel-id");

        if (StringUtils.hasText(hotelId)) {
            UserContext.setHotelId(Long.valueOf(hotelId));
        }

        log.info("拦截器解析 - User-Id: {}, hotel-id: {}", userId, hotelId);

        // 2. 存入 UserContext
        if (StringUtils.hasText(userId)) {
            UserContext.setUserId(Long.valueOf(userId));
        }

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 3. 必须清理，防止内存泄露和线程池污染
        UserContext.clear();
    }
}