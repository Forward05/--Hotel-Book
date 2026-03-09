package com.demo.modules.paymentservice.service.ServiceImpl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.demo.modules.paymentservice.config.RabbitMQConfig;
import com.demo.modules.paymentservice.domain.dto.PayMentDTO;
import com.demo.modules.paymentservice.domain.entity.PaymentRecord;
import com.demo.modules.paymentservice.mapper.PaymentMapper;
import com.demo.modules.paymentservice.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl extends ServiceImpl<PaymentMapper, PaymentRecord> implements PaymentService {
    private final RabbitTemplate rabbitTemplate;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pay(PayMentDTO dto) {
        log.info("开始处理支付业务，订单号：{}", dto.getOrderNo());

        // 1. 幂等校验：检查是否已有支付成功的记录
        PaymentRecord existing = this.getOne(new LambdaQueryWrapper<PaymentRecord>()
                .eq(PaymentRecord::getOrderNo, dto.getOrderNo())
                .eq(PaymentRecord::getPaymentStatus, 1));
        if (existing != null) {
            log.warn("订单 {} 已支付成功，无需重复处理", dto.getOrderNo());
            return;
        }

        // 2. 构造支付记录
        PaymentRecord paymentRecord = new PaymentRecord();
        BeanUtil.copyProperties(dto, paymentRecord);
        paymentRecord.setPaymentStatus(1); // 1-支付成功
        paymentRecord.setPaymentTime(LocalDateTime.now());
        paymentRecord.setTransactionNo(UUID.randomUUID().toString());

        // 3. 持久化记录（如果 order_no 有唯一索引，这里报错会触发事务回滚）
        try {
            this.save(paymentRecord);
            log.info("支付记录保存成功，ID: {}", paymentRecord.getId());
        } catch (Exception e) {
            log.error("保存支付记录失败，可能存在唯一索引冲突：{}", e.getMessage());
            throw new RuntimeException("支付记录保存失败，请检查订单状态");
        }

        // 4. 构建 MQ 消息体
        Map<String, Object> msg = new HashMap<>();
        msg.put("orderNo", paymentRecord.getOrderNo());
        msg.put("userId", paymentRecord.getUserId());
        msg.put("payTime", paymentRecord.getPaymentTime().toString());
        msg.put("amount", paymentRecord.getPaymentAmount());
        msg.put("paymentMethod", paymentRecord.getPaymentMethod());

        // 5. 发送消息
        try {
            rabbitTemplate.convertAndSend("pay.success.exchange", "pay.success", msg);
            log.info("支付成功消息已发送至 MQ，单号：{}", paymentRecord.getOrderNo());
        } catch (Exception e) {
            log.error("MQ 消息发送失败：", e);
            // 根据业务需求决定是否抛出异常回滚事务
            throw new RuntimeException("消息服务异常，支付取消");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String refund(String orderNo) {
        PaymentRecord paymentRecord = baseMapper.selectOne(new LambdaQueryWrapper<PaymentRecord>()
                .eq(PaymentRecord::getOrderNo, orderNo)
                .eq(PaymentRecord::getPaymentStatus, 1));
        if (paymentRecord == null) {
            throw new RuntimeException("订单不存在或已退款");
        }

        return paymentRecord.getTransactionNo();
    }
}
