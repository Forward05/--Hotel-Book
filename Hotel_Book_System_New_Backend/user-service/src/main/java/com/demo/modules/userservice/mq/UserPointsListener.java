package com.demo.modules.userservice.mq;

import com.demo.modules.commoncore.utils.UserContext;
import com.demo.modules.userservice.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserPointsListener {
    private final UserService userService; // 你的用户服务实现类

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "user.points.queue", durable = "true"),
            exchange = @Exchange(name = "pay.success.exchange", type = ExchangeTypes.TOPIC),
            key = "pay.success"
    ))
    public void listenPaymentSuccess(Map<String, Object> msg) {
        log.info("【用户服务】接收到支付成功消息，准备加积分：{}", msg);

        try {
            // 1. 解析参数
            // 注意：msg 里的 key 要和 payment-service 发出的一致
            String orderNo = (String) msg.get("orderNo");
            // 这里的 userId 你可能需要从订单详情里查，或者让支付消息把 userId 也发出来
            Long userId = Long.valueOf(msg.get("userId").toString());
            System.out.println("加积分队列：" + userId);
            Double amount = Double.valueOf(msg.get("amount").toString());

            // 2. 执行本地加积分逻辑
            userService.addPoints(userId, amount);
            log.info("订单 {} 积分补偿成功", orderNo);

        } catch (Exception e) {
            log.error("加积分业务处理异常", e);
            throw new RuntimeException("积分增加失败");
        }
    }

    //监听订单取消 -> 扣积分
    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "point.deduct.queue", durable = "true"),
            exchange = @Exchange(name = "order.cancel.exchange", type = ExchangeTypes.TOPIC),
            key = "order.cancel.key"
    ))
    public void handleOrderCancel(Map<String, Object> msg) {
        Integer status = Integer.valueOf(msg.get("status").toString());
        if (status == 2) {
            log.info("订单取消，回滚积分消息: {}", msg);
            Long userId = Long.valueOf(msg.get("userId").toString());
            String orderNo = (String) msg.get("orderNo");
            Double refundPoints = Double.valueOf(msg.get("refundPoints").toString());

            userService.updatePoints(userId, orderNo, refundPoints, 2);
        }
    }
}