package com.demo.modules.orderservice.Task;

import com.demo.modules.orderservice.mapper.OrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Slf4j
@Component
public class OrderCompletionTask {

    @Autowired
    private OrderMapper orderMapper;

    /**
     * 定时任务每天下午 4 点 (16:00:00) 触发，对订单设置已完成
     */
    @Scheduled(cron = "0 0 16 * * ?")
    public void autoCheckOrderCompletion() {
        log.info("开始执行定时任务：判定订单完成状态...");

        LocalDate today = LocalDate.now();
        try {
            // 将所有状态为“已支付”且退房日期 <= 今天的订单改为“已完成”
            int affectedRows = orderMapper.completePastOrders(today);

            log.info("定时任务执行成功。更新订单数量：{}", affectedRows);
        } catch (Exception e) {
            log.error("定时任务执行异常: ", e);
        }
    }
}
