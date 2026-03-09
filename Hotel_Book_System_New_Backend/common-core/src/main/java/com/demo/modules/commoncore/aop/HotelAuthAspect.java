package com.demo.modules.commoncore.aop;

import com.demo.modules.commoncore.annotation.CheckHotelAuth;
import com.demo.modules.commoncore.utils.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import java.lang.reflect.Field;
import java.util.List;

@Aspect
@Component
@Slf4j
public class HotelAuthAspect {
    @Before("@annotation(checkHotelAuth)")
    public void doBefore(JoinPoint joinPoint, CheckHotelAuth checkHotelAuth) {
        // 1. 获取当前请求对象
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return;
        }
        HttpServletRequest request = attributes.getRequest();

        // 2. 从 Request Attribute 中提取 Filter 存入的信息
        Long loginUserHotelId = (Long) request.getAttribute("CURRENT_USER_HOTEL_ID");
        List<String> roles = (List<String>) request.getAttribute("CURRENT_USER_ROLES");

        if (roles == null) {
            log.error("鉴权切面未获取到角色信息，请检查 Filter 是否正确设置 Attribute");
            throw new RuntimeException("身份验证失效，请重新登录");
        }

        // 3. 逻辑判定：超级管理员 (SUPER_ADMIN) 拥有全局权限，直接放行
        if (roles.contains("ADMIN")) {
            return;
        }

        // 4. 逻辑判定：酒店管理员 (HOTEL_MANAGER) 必须校验 hotelId
        if (roles.contains("HOTEL_MANAGER")) {
            Long requestHotelId = getHotelIdFromArgs(joinPoint, checkHotelAuth.value());

            if(requestHotelId == null){
                requestHotelId= UserContext.getHotelId();
            }

            if (requestHotelId == null) {
                log.warn("方法标注了 @CheckHotelAuth 但未找到名为 {} 的参数", checkHotelAuth.value());
                throw new RuntimeException("参数传递错误");
            }

            // 核心比对：管理员的 hotelId 必须与请求参数一致
            // 如果管理员的 hotelId 是 -1（理论上不应该，但需防范），或者不等于请求 ID，则拦截
            if (loginUserHotelId == null || loginUserHotelId == -1L || !loginUserHotelId.equals(requestHotelId)) {
                log.warn("越权操作拦截! 登录管理员酒店ID: {}, 尝试访问酒店ID: {}", loginUserHotelId, requestHotelId);
                throw new RuntimeException("鉴权失败：您无权操作其他酒店的数据");
            }
        }

        // 5. 如果是普通用户就不管，就越权访问抛出错误
        if (!roles.contains("ADMIN") && !roles.contains("HOTEL_MANAGER")) {
            log.warn("非法访问！用户角色 {} 尝试访问管理接口", roles);
            throw new RuntimeException("鉴权失败：您没有管理权限");
        }
    }

    /**
     * 使用反射获取方法参数中指定名称的值
     */
    // 在 HotelAuthAspect 中增加对 DTO 对象的支持
    private Long getHotelIdFromArgs(JoinPoint joinPoint, String paramName) {
        Object[] args = joinPoint.getArgs();
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String[] parameterNames = signature.getParameterNames();

        for (int i = 0; i < args.length; i++) {
            // 情况 A: 参数名直接匹配 (Long hotelId)
            if (parameterNames[i].equals(paramName)) {
                return parseLong(args[i]);
            }
            // 情况 B: 参数是一个对象，尝试读取其内部属性 (如 HotelDTO.hotelId)
            if (args[i] != null && !isPrimitive(args[i])) {
                try {
                    Field field = args[i].getClass().getDeclaredField(paramName);
                    field.setAccessible(true);
                    return parseLong(field.get(args[i]));
                } catch (NoSuchFieldException | IllegalAccessException ignored) {

                }
            }
        }
        return null;
    }
    /**
     * 将对象安全转换为 Long
     */
    private Long parseLong(Object obj) {
        if (obj == null) return null;
        if (obj instanceof Long) return (Long) obj;
        if (obj instanceof Integer) return ((Integer) obj).longValue();
        if (obj instanceof String) {
            try {
                return Long.parseLong((String) obj);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    /**
     * 判断是否为基本类型或包装类、String
     */
    private boolean isPrimitive(Object obj) {
        try {
            return obj.getClass().isPrimitive()
                    || obj instanceof String
                    || obj instanceof Number
                    || obj instanceof Boolean;
        } catch (Exception e) {
            return false;
        }
    }
}