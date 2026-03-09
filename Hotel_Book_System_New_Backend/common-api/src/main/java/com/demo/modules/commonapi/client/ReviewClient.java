package com.demo.modules.commonapi.client;

import com.demo.modules.commonapi.dto.ReviewStatsDTO;
import com.demo.modules.commoncore.domain.Result;

import com.demo.modules.commonapi.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;
import java.util.Set;

@FeignClient(name = "review-service",configuration = FeignConfig.class)
public interface ReviewClient {
    @GetMapping("/review/user/get-reviewed-ids")
    Result getReviewedIds(@RequestParam("orderIds") List<Long> orderIds);

    // 获取评价统计
    @GetMapping("/review/hotel/reviews/statistics")
    Result getReviewStats( @RequestParam("hotelId") Long hotelId);
}
