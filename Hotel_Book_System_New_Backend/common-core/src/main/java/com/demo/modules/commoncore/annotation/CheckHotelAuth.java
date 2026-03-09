package com.demo.modules.commoncore.annotation;

import java.lang.annotation.*;

/**
 * 酒店权限校验注解
 * 用于校验当前登录管理员是否有权操作指定的 hotelId
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CheckHotelAuth {
    /**
     * 方法参数中 hotelId 的名称，默认为 "hotelId"
     */
    String value() default "hotelId";
}
