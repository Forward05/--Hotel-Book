package com.demo.modules.paymentservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.demo.modules.paymentservice.domain.dto.PayMentDTO;
import com.demo.modules.paymentservice.domain.entity.PaymentRecord;

public interface PaymentService extends IService<PaymentRecord> {
    void pay(PayMentDTO dto);

    String refund(String orderNo);
}
