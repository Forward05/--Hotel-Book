package com.demo.modules.roomservice.Task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.demo.modules.roomservice.domain.entity.RoomInventory;
import com.demo.modules.roomservice.domain.entity.RoomType;
import com.demo.modules.roomservice.mapper.RoomInventoryMapper;
import com.demo.modules.roomservice.service.RoomTypeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class RoomInventoryTask {

    private final RoomTypeService roomTypeService;

    private final RoomInventoryMapper inventoryMapper;

    // 每天凌晨 1 点执行
    @Scheduled(cron = "0 0 1 * * ?")
    public void complementInventory() {
        log.info("开始执行库存补全定时任务...");

        // 1. 查询所有在架房型
        List<RoomType> roomTypes = roomTypeService.lambdaQuery()
                .eq(RoomType::getStatus, 1)
                .list();

        // 2. 为每个房型补全第 30 天后的那一天库存
        LocalDate targetDate = LocalDate.now().plusDays(30);

        for (RoomType type : roomTypes) {
            RoomInventory exist = inventoryMapper.selectOne(new LambdaQueryWrapper<RoomInventory>()
                    .eq(RoomInventory::getRoomTypeId, type.getId())
                    .eq(RoomInventory::getCheckDate, targetDate));

            if (exist == null) {
                RoomInventory inv = new RoomInventory()
                        .setRoomTypeId(type.getId())
                        .setCheckDate(targetDate)
                        .setTotalQuantity(type.getTotalQuantity())
                        .setAvailableQuantity(type.getTotalQuantity())
                        .setLockedQuantity(0);
                inventoryMapper.insert(inv);
            }
        }
        log.info("定时任务执行完毕");
    }
}
