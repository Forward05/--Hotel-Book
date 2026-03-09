package com.demo.modules.roomservice.controller;

import com.demo.modules.commoncore.domain.Result;
import com.demo.modules.roomservice.service.RoomInventoryService;
import com.demo.modules.roomservice.service.RoomTypeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/roomInventory")
@RequiredArgsConstructor
public class RoomInventoryController {
    private final RoomTypeService roomTypeService;

    private final RoomInventoryService roomInventoryService;

    /**
     * 初始化/同步房型库存
     */
    @PostMapping("/stock/init")
    public Result initStock(@RequestParam Long roomTypeId, @RequestParam Integer totalQuantity) {
        log.info("手动触发房型库存初始化: 房型ID={}, 总数量={}", roomTypeId, totalQuantity);

        try {
            roomTypeService.initInventory(roomTypeId, totalQuantity);
            return Result.success("库存初始化成功（未来30天）");
        } catch (Exception e) {
            log.error("库存初始化失败", e);
            return Result.error(500, "初始化异常: " + e.getMessage());
        }
    }


    /**
     * 获取某日期可入住的酒店ID列表，供给hotelservice查询服务和es
     * @param checkIn
     * @param checkOut
     * @return
     */
    @GetMapping("/available-hotel-ids")
    public Result getAvailableHotelIds(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate checkIn,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate checkOut) {

        List<Long> availableHotelIds = roomInventoryService.findAvailableHotelIds(checkIn, checkOut);
        return Result.success(availableHotelIds);
    }


    /**
     * 获取某酒店某日期可入住的房型ID列表，供给hotelservice查询服务和es
     * @param hotelId
     * @param checkIn
     * @param checkOut
     * @return
     */
    @GetMapping("/stock")
    public Result getRoomStock(
            @RequestParam Long hotelId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate checkIn,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate checkOut) {

        // 调用 Service 获取 Map 结构
        Map<Long, Integer> stockMap = roomInventoryService.getMinStockMap(hotelId, checkIn, checkOut);

        return Result.success(stockMap);
    }
}
