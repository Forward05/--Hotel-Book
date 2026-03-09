package com.demo.modules.hotelservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.demo.modules.hotelservice.domain.entity.HotelFacility;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface HotelFacilityMapper extends BaseMapper<HotelFacility> {

    List<HotelFacility> selectByHotelIds(List<Long> hotelIds);
}
