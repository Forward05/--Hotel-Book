package com.demo.modules.roomservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.demo.modules.commonapi.dto.RoomInventoryDTO;
import com.demo.modules.roomservice.domain.entity.RoomInventory;
import com.demo.modules.roomservice.domain.entity.RoomType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface RoomTypeMapper extends BaseMapper<RoomType> {

    void saveOrUpdateBatch(List<RoomInventory> inventoryList);

    @Select("SELECT DISTINCT hotel_id " +
            "FROM room_type " +
            "WHERE status = 1 AND id IN (" +
            "    SELECT room_type_id " +
            "    FROM room_inventory " +
            "    WHERE check_date >= #{checkIn} " +
            "    AND check_date < #{checkOut} " +
            "    AND (available_quantity - locked_quantity) > 0 " +
            "    GROUP BY room_type_id " +
            "    HAVING COUNT(id) = #{days} " +
            ")")
    List<Long> selectAvailableHotelIds(
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut,
            @Param("days") long days);

    @Select("SELECT \n" +
            "    room_type_id, \n" +
            "    room_type_name, \n" +
            "    total_quantity, \n" +
            "    available_quantity, \n" +
            "    locked_quantity,\n" +
            "    actual_price as currentPrice\n" +
            "FROM view_hotel_room_inventory\n" +
            "WHERE hotel_id = #{hotelId} \n" +
            "  AND check_date = CURRENT_DATE;")
    List<RoomInventoryDTO> getTodayInventorySnapshot(Long hotelId);
}
