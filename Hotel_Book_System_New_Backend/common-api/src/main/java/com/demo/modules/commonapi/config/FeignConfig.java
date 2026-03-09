package com.demo.modules.commonapi.config;

import com.demo.modules.commoncore.utils.UserContext;
import feign.Logger;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import feign.codec.Decoder;
import feign.codec.Encoder;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectFactory;
import org.springframework.boot.autoconfigure.http.HttpMessageConverters;
import org.springframework.cloud.openfeign.support.SpringDecoder;
import org.springframework.cloud.openfeign.support.SpringEncoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Slf4j
@Configuration
public class FeignConfig implements RequestInterceptor{

    @Bean
    public Logger.Level feignLoggerLevel() {
        return Logger.Level.FULL; // 打印详细的请求头、路径和正文
    }

    @Bean
    public Decoder feignDecoder() {
        ObjectFactory<HttpMessageConverters> messageConverters = () -> {
            HttpMessageConverters converters = new HttpMessageConverters(
                    new MappingJackson2HttpMessageConverter()
            );
            return converters;
        };

        return new SpringDecoder(messageConverters);
    }

    @Bean
    public Encoder feignEncoder() {
        return new SpringEncoder(() -> new HttpMessageConverters(
                new MappingJackson2HttpMessageConverter()
        ));
    }

    @Override
    public void apply(RequestTemplate template) {
        // 1. 获取原始请求中的 Authorization 头 (透传 JWT)
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String authHeader = request.getHeader("Authorization");
            if (StringUtils.hasText(authHeader)) {
                template.header("Authorization", authHeader);
            }
        }
        if (RequestContextHolder.getRequestAttributes() == null) {
            // 标记为内部来源
            template.header("from-source", "internal");
        }

        // 2. 从自定义 UserContext 获取租户和用户关键信息
        Long userId = UserContext.getUserId();
        Long hotelId = UserContext.getHotelId(); // 获取当前管理员的酒店ID

        log.info(">>>> Feign 准备发送请求，当前 UserContext 中的 hotelId 为: {}", hotelId); // 确认这里不是 null

        if (userId != null) {
            template.header("User-Id", String.valueOf(userId));
        }

        // 关键点：必须透传 hotel-id，否则下游服务的租户插件会拿到默认值 0
        if (hotelId != null) {
            template.header("hotel-id", String.valueOf(hotelId));
        }

        log.info("Feign 链路透传完成: UserId={}, HotelId={}, Path={}",
                userId, hotelId, template.path());
    }
}
