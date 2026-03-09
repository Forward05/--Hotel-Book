package com.demo.modules.orderservice.mq;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.demo.modules.commonapi.client.PaymentClient;
import com.demo.modules.commonapi.client.RoomClient;
import com.demo.modules.commoncore.domain.Result;
import com.demo.modules.commoncore.utils.UserContext;
import com.demo.modules.orderservice.domain.entity.Order;
import com.demo.modules.orderservice.domain.entity.OrderItem;
import com.demo.modules.orderservice.domain.entity.RefundRecord;
import com.demo.modules.orderservice.mapper.OrderItemMapper;
import com.demo.modules.orderservice.mapper.OrderMapper;
import com.demo.modules.orderservice.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderProcessListener {
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final RoomClient roomClient;
    private final PaymentClient paymentClient;
    private final OrderService orderService;

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "pay.success.queue", durable = "true"),
            exchange = @Exchange(name = "pay.success.exchange", type = ExchangeTypes.TOPIC),
            key = "pay.success"
    ))
    public void listenPaymentSuccess(Map<String, Object> msg) {
        log.info("接收到支付成功消息：{}", msg);

        Integer paymentMethod = (Integer) msg.get("paymentMethod");

        String orderNo = (String) msg.get("orderNo");
        if (StrUtil.isBlank(orderNo)) return;

        // 1. 查询订单
        Order order = orderService.getOne(new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo));

        if (order == null) {
            log.error("监听到支付消息，但数据库中不存在订单：{}", orderNo);
            return;
        }

        // 2. 状态判断（幂等性）：只有状态为 1（待支付）的订单才处理
        if (order.getStatus() != 1) {
            log.warn("订单 {} 当前状态为 {}，无需处理支付逻辑", orderNo, order.getStatus());
            return;
        }

        // 3. 修改状态为 2（已支付）并保存
        order.setStatus(2);
        order.setPaymentTime(LocalDateTime.now());
        order.setPaymentMethod(paymentMethod);
        boolean updated = orderService.updateById(order);

        // 4 . 确认库存
        log.info("确认库存");
        OrderItem item = orderItemMapper.selectOne(new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId()));
        Result result = roomClient.confirmStock(item.getRoomTypeId(), item.getCheckInDate(), item.getCheckOutDate(), item.getQuantity());
        log.info("库存确认成功:" + result.getData());

        if (updated) {
            log.info("订单 {} 状态已成功更新为：已支付", orderNo);
        } else {
            log.error("订单 {} 状态更新失败", orderNo);
            throw new RuntimeException("订单状态更新失败"); // 抛出异常触发 MQ 重试
        }
    }


    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "order.cancel.queue", durable = "true"),
            exchange = @Exchange(name = "order.cancel.exchange", type = ExchangeTypes.TOPIC),
            key = "order.cancel.key"
    ))
    @Transactional(rollbackFor = Exception.class)
    public void listenOrderCanceled(Map<String, Object> msg) {
        try {
            log.info("接收到取消订单消息：{}", msg);
            String orderNo = (String) msg.get("orderNo");
            Long orderStatus = Long.valueOf((String) msg.get("orderStatus"));
            Order order = orderMapper.selectOne(new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo));
            if (order == null) {
                log.error("监听到取消订单消息，但数据库中不存在订单：{}", orderNo);
                return;
            }

            if (orderStatus == 2) {
                Double refundPointsObj = Double.valueOf(msg.get("refundPoints").toString());
                Object cancelTimeObj = msg.get("cancelTime");

                Result refundResult = paymentClient.refund(order.getOrderNo());

                RefundRecord refundRecord = new RefundRecord();
                refundRecord.setOrderId(order.getId());
                refundRecord.setOrderNo(order.getOrderNo());
                refundRecord.setRefundAmount(refundPointsObj);
                refundRecord.setRefundReason("用户取消订单");
                refundRecord.setRefundStatus(1);
                refundRecord.setRefundTime(LocalDateTime.parse(cancelTimeObj.toString()));
                refundRecord.setTransactionNo(refundResult.getData().toString());
            } else if (orderStatus == 1) {
                OrderItem item = orderItemMapper.selectOne(
                        new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())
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
                            order.getId(), item.getCheckInDate(), item.getCheckOutDate());
                }
            }


        } catch (Exception e) {
            log.error("取消订单消息处理失败：{}", e.getMessage());
        }
    }
}