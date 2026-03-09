package com.demo.modules.hotelservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.demo.modules.hotelservice.domain.entity.HotelApply;
import org.apache.ibatis.annotations.Mapper;
import com.demo.modules.hotelservice.domain.entity.HotelApply;

@Mapper
public interface HotelApplyMapper extends BaseMapper<HotelApply> {
}
