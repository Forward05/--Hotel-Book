package com.demo.modules.roomservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.demo.modules.roomservice.domain.entity.RoomInventory;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface RoomInventoryService extends IService<RoomInventory> {
    // 执行物理扣减
    void deduct(Long roomTypeId, List<LocalDate> dates, Integer num);
    // 执行物理释放
    void release(Integer status,Long roomTypeId, List<LocalDate> dates, Integer num);

    List<Long> findAvailableHotelIds(LocalDate checkIn, LocalDate checkOut);

    Map<Long, Integer> getMinStockMap(Long hotelId, LocalDate checkIn, LocalDate checkOut);
}
