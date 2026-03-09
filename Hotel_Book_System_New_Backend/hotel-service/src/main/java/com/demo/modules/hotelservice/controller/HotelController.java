package com.demo.modules.hotelservice.controller;

import com.demo.modules.commonapi.client.RoomClient;
import com.demo.modules.commoncore.annotation.CheckHotelAuth;
import com.demo.modules.commoncore.domain.Result;
import com.demo.modules.commoncore.utils.PageUtils;
import com.demo.modules.commoncore.utils.UserContext;
import com.demo.modules.hotelservice.domain.dto.HotelApplyDTO;
import com.demo.modules.hotelservice.domain.dto.HotelUpdateDTO;
import com.demo.modules.hotelservice.domain.dto.SearchDTO;
import com.demo.modules.hotelservice.domain.entity.Hotel;
import com.demo.modules.hotelservice.domain.vo.HotelDetailsVO;
import com.demo.modules.hotelservice.servicie.HotelApplyService;
import com.demo.modules.hotelservice.servicie.HotelService;
import com.demo.modules.hotelservice.servicie.esService.HotelSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@CrossOrigin
@RestController
@RequestMapping("/hotel")
@RequiredArgsConstructor
@Slf4j
public class HotelController {

    private final HotelService hotelService;

    private final HotelSearchService hotelSearchService;

    private final RoomClient roomClient;

    private final HotelApplyService hotelApplyService;

    /**
     * 获取酒店详情
     */
    @GetMapping("/{id}")
    public Result getHotelDetail(
            @PathVariable String id,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate checkIn,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate checkOut) {
        // 传递日期
        Long hotelId = Long.parseLong(id);
        HotelDetailsVO result = hotelService.getHotelDetail(hotelId, checkIn, checkOut);
        return Result.success(result);
    }

    /**
     * 获取酒店列表
     */
    @GetMapping("/list")
    public Result getHotelList(@RequestParam Map<String, Object> params) {
        PageUtils pages = hotelService.getHotelPageList(params);
        return Result.success().put("page", pages);
    }

    /**
     * ES全文搜索接口
     * 支持名称、地址、商圈等多字段搜索
     */
    @GetMapping("/search")
    public Result searchHotels(SearchDTO searchDTO) {
        try {
            List<Long> availableHotelIds = null;

            // 1. 如果用户选择了入住和离店日期，先去 room-service 查哪些酒店有房
            if (searchDTO.getCheckIn() != null && searchDTO.getCheckOut() != null) {
                Result roomResult = roomClient.getAvailableHotelIds(
                        searchDTO.getCheckIn(),
                        searchDTO.getCheckOut()
                );

                if (roomResult.getCode() == 200) {
                    // 得到有房的酒店 ID 集合
                    availableHotelIds = (List<Long>) roomResult.getData();

                    // 如果一个有房的都没有，直接返回空结果，没必要查 ES 了
                    if (availableHotelIds == null || availableHotelIds.isEmpty()) {
                        return Result.success().put("page", new PageUtils(0L, searchDTO.getSize().longValue(), searchDTO.getPage().longValue(), new ArrayList<>()));
                    }
                }
            }
            // 2. 执行 ES 搜索，传入过滤后的 ID 集合
            log.info("执行ES搜索，过滤ID范围: {}", availableHotelIds);
            PageUtils pageUtils = hotelSearchService.searchForConsumer(searchDTO, availableHotelIds);

            return Result.success().put("page", pageUtils);
        } catch (Exception e) {
            log.error("搜索失败", e);
            return Result.error(400, "搜索失败，请稍后重试");
        }
    }


    /**
     * 批量获取酒店名称
     */
    @PostMapping("/batch/names")
    public Map<Long, String> getHotelNames(@RequestBody List<Long> hotelIds) {
        return hotelService.getHotelNames(hotelIds);
    }


    /**
     * 个人用户提交入驻申请
     */
    @PostMapping("/submit")
    public Result submit(@RequestBody HotelApplyDTO dto) {
        // 获取当前登录用户ID
        Long userId = UserContext.getUserId();
        hotelApplyService.submitApply(userId, dto);
        return Result.success("申请提交成功，请留意站内信通知");
    }


    @PostMapping("/validate")
    public boolean validatedHotel(Long hotelId) {
        Hotel byId = hotelService.getById(hotelId);

        if (byId == null) {
            return false;
        }

        return true;
    }

}
