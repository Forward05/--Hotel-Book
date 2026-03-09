package com.demo.modules.commonapi.client;

import com.demo.modules.commonapi.config.FeignConfig;
import com.demo.modules.commonapi.dto.ManagerCreateDTO;
import com.demo.modules.commoncore.domain.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;


@FeignClient(name = "user-service", configuration = FeignConfig.class)
public interface UserClient {

    @PostMapping("/user/points/add")
    Result addPoints(@RequestParam Long userId, @RequestParam Double amount);


    // 远程初始化管理员和通知
    @PostMapping("/user/inner/initHotelManager")
    Result initHotelManager(@RequestBody ManagerCreateDTO dto);

    // 远程单发通知（用于驳回时）
    @PostMapping("/user/sendNotice")
    Result sendNotice(@RequestParam("userId") Long userId,
                      @RequestParam("title") String title,
                      @RequestParam("content") String content);
}
