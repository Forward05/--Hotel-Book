package com.demo.modules.hotelservice.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {
    public static final String HOTEL_EXCHANGE = "hotel.topic";
    public static final String HOTEL_SYNC_QUEUE = "hotel.sync.queue";
    public static final String HOTEL_DELETE_QUEUE = "hotel.delete.queue";
    public static final String SYNC_ROUTING_KEY = "hotel.insert";
    public static final String DELETE_ROUTING_KEY = "hotel.delete";

    // 死信队列配置
    public static final String HOTEL_DLX_EXCHANGE = "hotel.dlx.exchange";
    public static final String HOTEL_SYNC_DL_QUEUE = "hotel.sync.dl.queue";
    public static final String HOTEL_DELETE_DL_QUEUE = "hotel.delete.dl.queue";

    @Bean
    public TopicExchange hotelExchange() {
        return ExchangeBuilder.topicExchange(HOTEL_EXCHANGE).durable(true).build();
    }

    @Bean
    public DirectExchange hotelDlxExchange() {
        return ExchangeBuilder.directExchange(HOTEL_DLX_EXCHANGE).durable(true).build();
    }

    @Bean
    public Queue syncQueue() {
        return QueueBuilder.durable(HOTEL_SYNC_QUEUE)
                .deadLetterExchange(HOTEL_DLX_EXCHANGE)
                .deadLetterRoutingKey("sync.dl")
                .ttl(10000)
                .maxLength(10000)
                .build();
    }

    @Bean
    public Queue deleteQueue() {
        return QueueBuilder.durable(HOTEL_DELETE_QUEUE).build();
    }

    @Bean
    public Queue syncDlQueue() {
        return QueueBuilder.durable(HOTEL_SYNC_DL_QUEUE).build();
    }

    @Bean
    public Queue deleteDlQueue() {
        return QueueBuilder.durable(HOTEL_DELETE_DL_QUEUE).build();
    }

    @Bean
    public Binding syncBinding() {
        return BindingBuilder.bind(syncQueue()).to(hotelExchange()).with(SYNC_ROUTING_KEY);
    }

    @Bean
    public Binding deleteBinding() {
        return BindingBuilder.bind(deleteQueue()).to(hotelExchange()).with(DELETE_ROUTING_KEY);
    }

    @Bean
    public Binding syncDlBinding() {
        return BindingBuilder.bind(syncDlQueue()).to(hotelDlxExchange()).with("sync.dl");
    }

    @Bean
    public Binding deleteDlBinding() {
        return BindingBuilder.bind(deleteDlQueue()).to(hotelDlxExchange()).with("delete.dl");
    }

}