package com.demo.modules.hotelservice.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.demo.modules.commoncore.domain.Result;
import com.demo.modules.commoncore.utils.PageUtils;
import com.demo.modules.hotelservice.domain.entity.HotelApply;
import com.demo.modules.hotelservice.servicie.HotelSystemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/hotel/system")
@PreAuthorize("hasRole('ADMIN')") // 只有平台大管家能进
public class HotelSystemController {

    private final HotelSystemService hotelSystemService;

//    @PostMapping("/create")
//    public Result createHotel(@RequestBody HotelExposeDTO dto) {
//        // 1. 保存酒店基本信息
//        // 2. 创建或分配酒店管理员
//        // 3. 这里的 SQL 不会触发租户插件的过滤，因为超级管理员没有 hotelId 限制
//        return hotelSystemService.initNewHotel(dto);
//    }
    /**
     * ES搜索（管理员/租户版）
     * 需要认证，确保租户只能看到自己的数据
     */
//    @PreAuthorize("hasAnyRole('ADMIN', 'HOTEL_MANAGER')")
//    @CheckHotelAuth("tenantId")
//    @GetMapping("/search/admin")
//    public Result searchHotelsForAdmin(SearchDTO searchDTO,
//                                       @RequestHeader(value = "X-Tenant-Id", required = false) Long tenantId) {
//        try {
//            log.info("管理员ES搜索: {}, 租户ID: {}", searchDTO, tenantId);
//            PageUtils pageUtils = hotelSearchService.searchForAdmin(searchDTO, tenantId);
//            return Result.success().put("page", pageUtils);
//        } catch (Exception e) {
//            log.error("管理员ES搜索失败", e);
//            return Result.error(400, "搜索失败，请稍后重试");
//        }
//    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/apply/list")
    public Result getHotelApplyList(@RequestParam Map<String, Object> params) {
        PageUtils pageUtils = hotelSystemService.getApplyPages(params);
        return Result.success().put("page", pageUtils);
    }


    /**
     * 管理员审核逻辑
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/audit/apply")
    public Result audit(@RequestParam Long applyId,
                        @RequestParam boolean pass,
                        @RequestParam(required = false) String remark) {
        if(hotelSystemService.audit(applyId, pass, remark)){
            return Result.success("审核成功");
        }
        return Result.error(400, "审核失败，请稍后重试");
    }

}
