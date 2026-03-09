package com.demo.modules.paymentservice.controller;

import com.demo.modules.commoncore.domain.Result;
import com.demo.modules.paymentservice.domain.dto.PayMentDTO;
import com.demo.modules.paymentservice.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("payment")
public class PaymentController {
    private final PaymentService paymentService;

    @PostMapping("/pay")
    public Result pay(@RequestBody PayMentDTO dto){
        log.info("支付请求参数：{}", dto);
        paymentService.pay(dto);
        return Result.success("支付成功");
    }


    @PostMapping("/refund")
    public Result refund(String orderNo){
        log.info("退款请求参数：{}", orderNo);
        String transactionNo=paymentService.refund(orderNo);
        return Result.success("退款成功");
    }
}
