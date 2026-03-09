package com.demo.modules.hotelservice.controller;

import com.demo.modules.commoncore.domain.Result;
import com.demo.modules.commoncore.utils.UserContext;
import com.demo.modules.hotelservice.servicie.HotelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/hotel/dashboard")
public class HotelDashBoardController {
    @Autowired
    private HotelService hotelService;

    @GetMapping("/manager")
    public Result getManagerDashboard(){
        Long hotelId = UserContext.getHotelId();
        Map<String, Object> managerDashboard = hotelService.getManagerDashboard(hotelId);
        return Result.success(managerDashboard);
    }

}
