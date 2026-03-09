package com.demo.modules.hotelservice;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@SpringBootApplication(scanBasePackages = {
        "com.demo.modules.hotelservice",
        "com.demo.modules.common",
        "com.demo.modules.commoncore"
})
@EnableFeignClients(basePackages = "com.demo.modules.commonapi.client")
@MapperScan(basePackages = "com.demo.modules.hotelservice.mapper")
@EnableMethodSecurity
public class HotelServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(HotelServiceApplication.class, args);
    }

}
