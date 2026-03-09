package com.demo.modules.commonapi.client;

import com.demo.modules.commonapi.config.FeignConfig;
import com.demo.modules.commonapi.dto.RoomInventoryDTO;
import com.demo.modules.commonapi.vo.RoomTypeVO;
import com.demo.modules.commoncore.domain.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@FeignClient(name = "room-service", configuration = FeignConfig.class)
public interface RoomClient {

    @GetMapping("/roomType/min-price")
    Result getMinPriceByHotelIds(@RequestParam List<Long> hotelIds);


    @GetMapping("/roomType/list")
    List<RoomTypeVO> getRoomTypeList(@RequestParam Long hotelId);


    @GetMapping("/roomInventory/available-hotel-ids")
    Result getAvailableHotelIds(@RequestParam("checkIn") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate checkIn,
                                @RequestParam("checkOut") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate checkOut);

    /**
     * 获取指定酒店在日期范围内的各房型最小剩余库存
     * 返回格式：{ "房型ID": 剩余数 }
     */
    @GetMapping("/roomInventory/stock")
    Result getRoomStock(
            @RequestParam("hotelId") Long hotelId,
            @RequestParam("checkIn") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate checkIn,
            @RequestParam("checkOut") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate checkOut
    );


    @PutMapping("/roomType/stock/deduct")
    Result deductStock(
            @RequestParam("roomTypeId") Long roomTypeId,
            @RequestParam("num") Integer num,
            @RequestParam("checkInDate") String checkInDate,
            @RequestParam("checkOutDate") String checkOutDate);


    @PutMapping("/roomType/stock/release")
    Result releaseStock(@RequestParam("status") Integer status,
                        @RequestParam("roomTypeId") Long roomTypeId,
                        @RequestParam("num") Integer num,
                        @RequestParam("checkInDate") String checkInDate,
                        @RequestParam("checkOutDate") String checkOutDate);

    @PutMapping("/roomType/stock/confirm")
    Result confirmStock(
            @RequestParam("roomTypeId") Long roomTypeId,
            @RequestParam("checkInDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam("checkOutDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
            @RequestParam("num") Integer num);


    @GetMapping("/roomType/internal/inventory-stats")
    Result getInventoryStats(@RequestParam(value = "hotelId") Long hotelId);
}
