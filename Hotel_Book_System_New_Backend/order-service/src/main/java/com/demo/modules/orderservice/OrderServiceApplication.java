package com.demo.modules.orderservice;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;


@SpringBootApplication(scanBasePackages = {"com.demo.modules.orderservice",
        "com.demo.modules.common",
        "com.demo.modules.commoncore"})
@EnableFeignClients(basePackages = "com.demo.modules.commonapi.client")
@EnableDiscoveryClient
@MapperScan(basePackages = "com.demo.modules.orderservice.mapper")
@EnableScheduling
@EnableRabbit
public class OrderServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}
