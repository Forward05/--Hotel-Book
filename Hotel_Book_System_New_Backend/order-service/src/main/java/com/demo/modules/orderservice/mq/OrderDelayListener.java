package com.demo.modules.orderservice.mq;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.demo.modules.commonapi.client.RoomClient;
import com.demo.modules.orderservice.config.OrderDelayMqConfig;
import com.demo.modules.orderservice.domain.entity.Order;
import com.demo.modules.orderservice.domain.entity.OrderItem;
import com.demo.modules.orderservice.mapper.OrderItemMapper;
import com.demo.modules.orderservice.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class OrderDelayListener {

    private final OrderMapper orderMapper;

    private final OrderItemMapper orderItemMapper;

    // 注入 RoomClient 用来恢复库存
    private final RoomClient roomClient;

    @RabbitListener(queues = OrderDelayMqConfig.ORDER_DELAY_QUEUE)
    public void listenOrderDelay(Long orderId) {
        log.info("收到订单超时检查消息，ID: {}", orderId);

        Order order = orderMapper.selectById(orderId);

        // 状态为 1-待支付 时才需要取消
        if (order != null && order.getStatus() == 1) {
            // 1. 修改订单状态为 3-已取消
            order.setStatus(3);
            orderMapper.updateById(order);

            // 2. 查询对应的订单详情获取房型和日期
            // 注意：这里建议直接从 order 对象或 order_item 获取日期
            OrderItem item = orderItemMapper.selectOne(
                    new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId)
            );

            if (item != null) {
                // 3. 远程调用释放库存
                roomClient.releaseStock(
                        1,
                        item.getRoomTypeId(),
                        item.getQuantity(),
                        item.getCheckInDate().toString(),
                        item.getCheckOutDate().toString()
                );
                log.info("订单 {} 超时未支付，已成功释放 [{} 至 {}] 的库存",
                        orderId, item.getCheckInDate(), item.getCheckOutDate());
            }
        }
    }
}
