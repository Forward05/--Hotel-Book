package com.demo.modules.commonapi.client;

import com.demo.modules.commonapi.config.FeignConfig;
import com.demo.modules.commoncore.domain.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "payment-service", configuration = FeignConfig.class)
public interface PaymentClient {

    @PostMapping("/refund")
    public Result refund(String orderNo);
}
