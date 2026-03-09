package com.demo.modules.roomservice.controller;

import cn.hutool.core.bean.BeanUtil;
import com.demo.modules.commonapi.dto.RoomInventoryDTO;
import com.demo.modules.commonapi.vo.RoomDetailVO;
import com.demo.modules.commoncore.annotation.CheckHotelAuth;
import com.demo.modules.commoncore.domain.Result;
import com.demo.modules.commoncore.utils.UserContext;
import com.demo.modules.roomservice.domain.dto.RoomTypeDTO;
import com.demo.modules.roomservice.domain.entity.RoomType;
import com.demo.modules.roomservice.service.RoomTypeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Slf4j
@CrossOrigin
@RestController
@RequestMapping("/roomType")
public class RoomTypeController {

    private final RoomTypeService roomTypeService;

    public RoomTypeController(RoomTypeService roomTypeService) {
        this.roomTypeService = roomTypeService;
    }

    @PreAuthorize("hasRole('HOTEL_MANAGER')")
    @PostMapping
    public Result save(@RequestBody RoomTypeDTO roomTypeDTO) {
        return Result.success(roomTypeService.saveAndSync(roomTypeDTO));
    }

    @PostMapping("/admin/updateRoomType")
    @PreAuthorize("hasRole('HOTEL_MANAGER')")
    @CheckHotelAuth
    public Result update(@RequestBody RoomTypeDTO roomTypeDTO) {
        return Result.success(roomTypeService.updateAndSync(roomTypeDTO));
    }


    // 删除房型
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        return Result.success(roomTypeService.deleteAndSync(id));
    }

    /**
     * 批量获取酒店最低价格
     */
    @GetMapping("/min-price")
    public Result getMinPriceByHotelIds(@RequestParam List<Long> hotelIds) {
        Map<Long, Double> minPrices = roomTypeService.getMinPricesByHotelIds(hotelIds);
        return Result.success(minPrices);
    }
    /**
     * 获取酒店房型列表
     */
    @GetMapping("/list")
    public List<RoomType> getRoomTypeList(@RequestParam Long hotelId) {
        return roomTypeService.getRoomTypeList(hotelId);
    }


    /**
     * 扣减库存
     * 场景：用户下单时调用
     */
    @PutMapping("/stock/deduct")
    public Result deductStock(
            @RequestParam("roomTypeId") Long roomTypeId,
            @RequestParam("num") Integer num,
            @RequestParam("checkInDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkInDate,
            @RequestParam("checkOutDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOutDate) {

        log.info("接收到扣减库存请求: 房型={}, 数量={}, 日期={} 至 {}", roomTypeId, num, checkInDate, checkOutDate);

        // 1. 调用 Service 执行按天扣减逻辑
        boolean success = roomTypeService.deductStock(roomTypeId, checkInDate, checkOutDate, num);

        if (!success) {
            return Result.error(400, "该时段内房源库存不足，扣减失败");
        }

        // 2. 扣减成功，返回房型基础详情（用于订单服务生成快照）
        RoomType roomType = roomTypeService.getById(roomTypeId);
        RoomDetailVO vo = new RoomDetailVO();
        BeanUtil.copyProperties(roomType, vo);

        return Result.success(vo);
    }

    /**
     * 释放库存
     * 场景：订单超时、用户手动取消、支付失败
     */
    @PutMapping("/stock/release")
    public Result releaseStock(
            @RequestParam("status") Integer status,
            @RequestParam("roomTypeId") Long roomTypeId,
            @RequestParam("num") Integer num,
            @RequestParam("checkInDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkInDate,
            @RequestParam("checkOutDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOutDate) {

        log.info("接收到释放库存请求: 房型={}, 数量={}, 日期={} 至 {}", roomTypeId, num, checkInDate, checkOutDate);

        boolean success = roomTypeService.releaseStock(status,roomTypeId, checkInDate, checkOutDate, num);

        if (success) {
            return Result.success("库存释放成功");
        } else {
            return Result.error(500, "库存释放失败");
        }
    }


    @PutMapping("/stock/confirm")
    public Result confirmStock(
            @RequestParam("roomTypeId") Long roomTypeId,
            @RequestParam("checkInDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam("checkOutDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
            @RequestParam("num") Integer num){

        boolean success = roomTypeService.confirmStock(roomTypeId, checkIn, checkOut, num);
        return success ? Result.success("库存确认成功") : Result.error(500, "库存确认失败");
    }



    /**
     * 获取酒店今日所有房型的库存快照
     */
    @GetMapping("/internal/inventory-stats")
    Result getInventoryStats(@RequestParam(value = "hotelId") Long hotelId){
        return Result.success(roomTypeService.getTodayInventorySnapshot(hotelId));
    }


}
