package com.demo.modules.roomservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.demo.modules.commonapi.dto.RoomStockDTO;
import com.demo.modules.roomservice.domain.entity.RoomInventory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface RoomInventoryMapper extends BaseMapper<RoomInventory> {

    @Update("UPDATE room_inventory SET " +
            "available_quantity = available_quantity - #{num}, " +
            "locked_quantity = locked_quantity + #{num} " +
            "WHERE room_type_id = #{roomTypeId} AND check_date = #{date} " +
            "AND available_quantity >= #{num}")
    int deductDayStock(@Param("roomTypeId") Long roomTypeId,
                       @Param("date") LocalDate date,
                       @Param("num") Integer num);


    @Update("UPDATE room_inventory SET " +
            "available_quantity = available_quantity + #{num}, " +
            "locked_quantity = locked_quantity - #{num} " +
            "WHERE room_type_id = #{roomTypeId} AND check_date = #{date} " +
            "AND locked_quantity >= #{num}") // 确保锁定库存足够扣减，防止数据异常
    int releaseDayStockUnpayed(@Param("roomTypeId") Long roomTypeId,
                        @Param("date") LocalDate date,
                        @Param("num") Integer num);



    @Update("UPDATE room_inventory SET " +
            "available_quantity = available_quantity + #{num}, " +
            "sold_quantity = sold_quantity - #{num} " +
            "WHERE room_type_id = #{roomTypeId} AND check_date = #{date} ")
    int releaseDayStockPayed(@Param("roomTypeId") Long roomTypeId,
                        @Param("date") LocalDate date,
                        @Param("num") Integer num);





    @Update("UPDATE room_inventory SET " +
            "locked_quantity = locked_quantity - #{num}, " +
            "sold_quantity = sold_quantity + #{num} " +
            "WHERE room_type_id = #{roomTypeId} AND check_date = #{date} " +
            "AND locked_quantity >= #{num}")
    int confirmDayStock(@Param("roomTypeId") Long roomTypeId,
                        @Param("date") LocalDate date,
                        @Param("num") Integer num);


    /**
     * 查询指定酒店在日期区间内，各房型的最小可用库存
     * 逻辑：对日期区间内的数据按房型分组，取 available_stock 的最小值
     */
    List<RoomStockDTO> findMinStockGroupByType(
            @Param("hotelId") Long hotelId,
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut
    );
}
