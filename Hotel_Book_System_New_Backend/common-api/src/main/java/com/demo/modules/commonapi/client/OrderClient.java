package com.demo.modules.commonapi.client;

import com.demo.modules.commonapi.config.FeignConfig;
import com.demo.modules.commonapi.dto.OrderItemDTO;
import com.demo.modules.commonapi.dto.OrderSummaryDTO;
import com.demo.modules.commoncore.domain.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@FeignClient(name = "order-service", configuration = FeignConfig.class)
public interface OrderClient {

    @PostMapping("/orders/OrderItem/batch/items")
    Map<Long, OrderItemDTO> getItemsForReviews(@RequestBody List<Long> orderIds);

    @GetMapping("/orders/internal/order-summary")
    Result getOrderSummary(@RequestParam("hotelId") Long hotelId);
}
