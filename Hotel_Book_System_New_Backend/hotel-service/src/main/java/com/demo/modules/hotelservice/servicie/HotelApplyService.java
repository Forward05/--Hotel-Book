package com.demo.modules.hotelservice.servicie;

import com.baomidou.mybatisplus.extension.service.IService;

import com.demo.modules.hotelservice.domain.dto.HotelApplyDTO;
import com.demo.modules.hotelservice.domain.entity.HotelApply;


public interface HotelApplyService extends IService<HotelApply> {
    void submitApply(Long userId, HotelApplyDTO dto);
}
