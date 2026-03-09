package com.demo.modules.roomservice.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.format.datetime.standard.DateTimeFormatterRegistrar;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.time.format.DateTimeFormatter;

@Configuration
public class WebDateConfig implements WebMvcConfigurer {

    @Override
    public void addFormatters(FormatterRegistry registry) {
        DateTimeFormatterRegistrar registrar = new DateTimeFormatterRegistrar();
        // 1. 设置默认解析格式
        registrar.setDateFormatter(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        registrar.registerFormatters(registry);

        // 2. 特殊补丁：增加对斜杠格式的兼容转换
        registry.addConverter(String.class, java.time.LocalDate.class, source -> {
            if (source.contains("/")) {
                // 处理 2026/1/7 这种非标准格式
                String[] parts = source.split("/");
                if (parts.length == 3) {
                    return java.time.LocalDate.of(
                            Integer.parseInt(parts[0]),
                            Integer.parseInt(parts[1]),
                            Integer.parseInt(parts[2])
                    );
                }
            }
            // 默认走标准格式
            return java.time.LocalDate.parse(source, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        });
    }
}
