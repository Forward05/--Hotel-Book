package com.demo.modules.paymentservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    public static final String PAY_EXCHANGE = "pay.success.exchange";

    public static final String PAY_QUEUE = "pay.success.queue";

    public static final String PAY_ROUTING_KEY = "pay.success";

    // 1. 定义交换机
    @Bean
    public TopicExchange payExchange() {
        return new TopicExchange(PAY_EXCHANGE, true, false);
    }

    // 2. 定义队列
    @Bean
    public Queue payQueue() {
        return new Queue(PAY_QUEUE, true); // durable: true 开启持久化
    }

    // 3. 绑定队列到交换机
    @Bean
    public Binding payBinding() {
        return BindingBuilder.bind(payQueue()).to(payExchange()).with(PAY_ROUTING_KEY);
    }
}
