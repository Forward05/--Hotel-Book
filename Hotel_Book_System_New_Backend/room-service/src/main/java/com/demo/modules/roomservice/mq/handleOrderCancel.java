package com.demo.modules.roomservice.mq;

import com.demo.modules.roomservice.service.RoomInventoryService;
import com.demo.modules.roomservice.service.RoomTypeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class handleOrderCancel {
    private final RoomTypeService roomTypeService;// 假设这是你的库存处理类

    private final ObjectMapper objectMapper; // 注入 Jackson 对象映射器

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "room.release.queue", durable = "true"),
            exchange = @Exchange(name = "order.cancel.exchange", type = ExchangeTypes.TOPIC),
            key = "order.cancel.key"
    ))
    public void handleOrderCancel(Map<String, Object> msg) {
        log.info("接收到订单取消消息，准备释放库存：{}", msg);

        try {
            String orderNo = (String) msg.get("orderNo");
            Long roomTypeId = Long.valueOf(msg.get("roomTypeId").toString());
            Integer quantity = Integer.valueOf(msg.get("quantity").toString());
            Integer status = Integer.valueOf(msg.get("status").toString());

            LocalDate checkIn = objectMapper.convertValue(msg.get("checkInDate"), LocalDate.class);
            LocalDate checkOut = objectMapper.convertValue(msg.get("checkOutDate"), LocalDate.class);

            roomTypeService.releaseStock(status, roomTypeId, checkIn, checkOut, quantity);

            log.info("订单 {} 关联库存已成功释放", orderNo);
        } catch (Exception e) {
            log.error("库存释放消费失败，消息内容: {}, 原因: ", msg, e);
            // 这里可以考虑抛出异常触发重试，或者记录到死信队列
            throw new RuntimeException("库存释放失败", e);
        }
    }
}
