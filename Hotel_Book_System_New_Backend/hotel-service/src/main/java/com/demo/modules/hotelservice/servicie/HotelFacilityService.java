package com.demo.modules.hotelservice.servicie;

import com.demo.modules.hotelservice.domain.entity.HotelFacility;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

public interface HotelFacilityService extends IService<HotelFacility> {
    Map<Long, List<HotelFacility>> getByHotelIds(List<Long> hotelIds);
}
