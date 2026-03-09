package com.demo.modules.roomservice.service.serviceImpl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.demo.modules.commonapi.dto.RoomStockDTO;
import com.demo.modules.roomservice.domain.entity.RoomInventory;
import com.demo.modules.roomservice.mapper.RoomInventoryMapper;
import com.demo.modules.roomservice.mapper.RoomTypeMapper;
import com.demo.modules.roomservice.service.RoomInventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoomInventoryServiceImpl extends ServiceImpl<RoomInventoryMapper, RoomInventory> implements RoomInventoryService {
    private final RoomTypeMapper roomTypeMapper;

    private final RoomInventoryMapper inventoryMapper;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deduct(Long roomTypeId, List<LocalDate> dates, Integer num) {
        for (LocalDate date : dates) {
            int rows = baseMapper.deductDayStock(roomTypeId, date, num);
            if (rows == 0) {
                log.error("库存扣减失败！房型ID: {}, 日期: {}, 所需数量: {}", roomTypeId, date, num);
                throw new RuntimeException("日期 " + date + " 库存不足");
            }
        }
    }

    // 订单没成功或者取消之后释放库存
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void release(Integer status, Long roomTypeId, List<LocalDate> dates, Integer num) {
        for (LocalDate date : dates) {
            int rows=0;
            if(status==1){//待支付
                rows = baseMapper.releaseDayStockUnpayed(roomTypeId, date, num);
            }else if(status==2){//已支付
                rows = baseMapper.releaseDayStockPayed(roomTypeId, date, num);
            }

            if (rows == 0) {
                throw new RuntimeException("日期 " + date + " 释放失败");
            }
        }
    }

    @Override
    public List<Long> findAvailableHotelIds(LocalDate checkIn, LocalDate checkOut) {
        // 1. 计算入住的总天数
        long daysBetween = ChronoUnit.DAYS.between(checkIn, checkOut);
        if (daysBetween <= 0) return Collections.emptyList();

        // 2. 调用 Mapper 执行高效查询
        return roomTypeMapper.selectAvailableHotelIds(checkIn, checkOut, daysBetween);
    }


    @Override
    public Map<Long, Integer> getMinStockMap(Long hotelId, LocalDate checkIn, LocalDate checkOut) {
        // 1. 查询该酒店在日期范围内的所有库存记录
        List<RoomStockDTO> stocks = inventoryMapper.findMinStockGroupByType(hotelId, checkIn, checkOut);

        // 2. 转换为 Map 结构供 Hotel-Service 使用
        return stocks.stream().collect(Collectors.toMap(
                RoomStockDTO::getRoomTypeId,
                RoomStockDTO::getMinStock
        ));
    }
}
