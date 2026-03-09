package com.demo.modules.roomservice;

import com.demo.modules.roomservice.domain.entity.RoomType;
import com.demo.modules.roomservice.service.RoomTypeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
public class InventoryInitTest {

    @Autowired
    private RoomTypeService roomTypeService;

    @Test
    void initAllRoomInventory() {
        // 1. 查询库中所有的房型（不管是否上架，先都初始化了）
        List<RoomType> roomTypes = roomTypeService.list();

        System.out.println("开始批量初始化库存，总房型数：" + roomTypes.size());

        for (RoomType roomType : roomTypes) {
            try {
                // 2. 调用初始化逻辑
                roomTypeService.initInventory(roomType.getId(), roomType.getTotalQuantity());

                System.out.println("房型 [" + roomType.getName() + "] 初始化成功");
            } catch (Exception e) {
                System.err.println("房型 [" + roomType.getName() + "] 初始化失败: " + e.getMessage());
            }
        }

        System.out.println("所有房型库存初始化任务完成！");
    }

    @Test
    void test() {
        roomTypeService.getTodayInventorySnapshot(2L);
    }
}
