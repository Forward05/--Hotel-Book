package com.demo.modules.commonapi.client;

import com.demo.modules.commonapi.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(value = "hotel-service",configuration = FeignConfig.class)
public interface HotelClient {
    @PostMapping("/hotel/batch/names")
    Map<Long, String> getHotelNames(@RequestBody List<Long> hotelIds);

    @PostMapping("/hotel/validate")
    boolean validatedHotel(Long hotelId);
}
