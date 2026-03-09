package com.demo.modules.hotelservice.controller;

import com.demo.modules.commoncore.annotation.CheckHotelAuth;
import com.demo.modules.commoncore.domain.Result;
import com.demo.modules.commoncore.utils.PageUtils;
import com.demo.modules.commoncore.utils.UserContext;
import com.demo.modules.hotelservice.domain.dto.*;
import com.demo.modules.hotelservice.servicie.HotelAdminService;
import com.demo.modules.hotelservice.servicie.HotelService;
import com.demo.modules.hotelservice.servicie.esService.HotelSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@CrossOrigin
@RestController
@RequestMapping("/hotel/admin")
@RequiredArgsConstructor
@Slf4j
public class HotelAdminController {
    private final HotelAdminService hotelAdminService;

    private final HotelSearchService hotelSearchService;

    /**
     * 查询酒店列表（带租户隔离）
     */
    @GetMapping("/Hotelmanager")
    @PreAuthorize("hasRole('HOTEL_MANAGER')")
    @CheckHotelAuth
    public Result getHotelForManager() {
        // 从 UserContext 获取当前管理员所属酒店 ID（租户隔离核心）
        Long hotelId = UserContext.getHotelId();
        log.info("管理员查询酒店列表，当前酒店ID: {}", hotelId);
        return Result.success(hotelAdminService.queryHotel(hotelId));
    }

    /**
     * 修改酒店信息
     */
    @PostMapping("/updateHotelInfo")
    @PreAuthorize("hasRole('HOTEL_MANAGER')")
    @CheckHotelAuth
    public Result updateHotel(@RequestBody HotelUpdateDTO dto) {
        Long hotelId = UserContext.getHotelId();
        if(hotelAdminService.updateHotelInfo(hotelId, dto)){
            return Result.success("修改成功");
        }
        return Result.error(400, "修改失败");
    }
    

    /**
     * 修改酒店地址
     */
    @PostMapping("/updateHotelAddress")
    @PreAuthorize("hasRole('HOTEL_MANAGER')")
    @CheckHotelAuth
    public Result updateHotelAddress(@RequestBody AddressDTO dto){
        Long hotelId = UserContext.getHotelId();
        if(hotelAdminService.UpdateHotelAddress(hotelId, dto)){
            return Result.success("修改成功");
        }
        return Result.error(400, "修改失败");
    }

    /**
     * 修改酒店标签
     */
    @PostMapping("/updateHotelTags")
    @PreAuthorize("hasRole('HOTEL_MANAGER')")
    @CheckHotelAuth
    public Result batchUpdateHotelTags(@RequestBody List<TagDTO> dtos) {
        Long hotelId = UserContext.getHotelId();
        if(hotelAdminService.batchUpdateHotelTags(hotelId, dtos)){
            return Result.success("修改成功");
        }
        return Result.error(400, "修改失败");
    }


    /**
     * 修改酒店政策
     */
    @PostMapping("/updateHotelPolicy")
    @PreAuthorize("hasRole('HOTEL_MANAGER')")
    @CheckHotelAuth
    public Result batchUpdateHotelPolicy(@RequestBody List<PoliciesDTO> dtos) {
        Long hotelId = UserContext.getHotelId();
        if(hotelAdminService.batchUpdateHotelPolicy(hotelId, dtos)){
            return Result.success("修改成功");
        }
        return Result.error(400, "修改失败");
    }


    /**
     * 修改酒店设施
     */
    @PostMapping("/updateHotelFacility")
    @PreAuthorize("hasRole('HOTEL_MANAGER')")
    @CheckHotelAuth
    public Result batchUpdateHotelFacility(@RequestBody List<FacilitiesDTO> dtos) {
        Long hotelId = UserContext.getHotelId();
        if(hotelAdminService.batchUpdateHotelFacility(hotelId, dtos)){
            return Result.success("修改成功");
        }
        return Result.error(400, "修改失败");
    }



}
