package com.demo.modules.userservice;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication(scanBasePackages = {
        "com.demo.modules.userservice",
        "com.demo.modules.common",
        "com.demo.modules.commoncore"
})
@MapperScan("com.demo.modules.userservice.mapper")
@EnableFeignClients(basePackages = "com.demo.modules.commonapi.client")
public class UserServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }
}
