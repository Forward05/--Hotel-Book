package com.demo.modules.roomservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.demo.modules.commonapi.dto.RoomInventoryDTO;
import com.demo.modules.roomservice.domain.dto.RoomTypeDTO;
import com.demo.modules.roomservice.domain.entity.RoomType;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface RoomTypeService extends IService<RoomType> {
    Map<Long, Double> getMinPricesByHotelIds(List<Long> hotelIds);

    boolean saveAndSync(RoomTypeDTO roomTypeDTO);

    boolean updateAndSync(RoomTypeDTO roomTypeDTO);

    boolean deleteAndSync(Long id);

    boolean deductStock(Long roomTypeId, LocalDate checkIn, LocalDate checkOut, Integer num);

    boolean releaseStock(Integer status, Long roomTypeId, LocalDate checkIn, LocalDate checkOut, Integer num);

    void initInventory(Long roomTypeId, Integer totalQuantity);

    boolean confirmStock(Long roomTypeId, LocalDate checkIn, LocalDate checkOut, Integer num);

    List<RoomType> getRoomTypeList(Long hotelId);

    List<RoomInventoryDTO> getTodayInventorySnapshot(Long hotelId);

}
