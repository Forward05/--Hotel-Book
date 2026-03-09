package com.demo.modules.paymentservice;

import com.demo.modules.paymentservice.domain.dto.PayMentDTO;
import com.demo.modules.paymentservice.service.PaymentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class PaymentServiceApplicationTests {
    @Autowired
    private PaymentService payMentService;

    @Test
    void contextLoads() {
    }

    @Test
    void pay(){
        PayMentDTO payMentDTO = new PayMentDTO();
        payMentDTO.setOrderNo("2005127541292089344");
        payMentDTO.setPaymentAmount(300.0);
        payMentDTO.setPaymentMethod(1);
        payMentService.pay(payMentDTO);
    }

}
