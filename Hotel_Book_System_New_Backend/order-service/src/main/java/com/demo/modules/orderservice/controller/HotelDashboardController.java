package com.demo.modules.orderservice.controller;

import com.demo.modules.commoncore.annotation.CheckHotelAuth;
import com.demo.modules.commoncore.domain.Result;
import com.demo.modules.commoncore.utils.UserContext;
import com.demo.modules.orderservice.domain.vo.HotelDashboardVO;
import com.demo.modules.orderservice.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders/dashboard")
public class HotelDashboardController {

    @Autowired
    private OrderService orderService;

    @GetMapping("/all")
    @CheckHotelAuth
    public Result getDashboardData() {
        Long hotelId= UserContext.getHotelId();
        HotelDashboardVO vo = new HotelDashboardVO();
        // 填充各模块数据ss
        vo.setSnapshot(orderService.getTodaySnapshot(hotelId));
        vo.setRevenueTrend(orderService.getRevenueTrend(hotelId));
        vo.setRoomTypeDist(orderService.getRoomTypeDistribution(hotelId));
 
        return Result.success(vo);
    }
}
