package com.demo.modules.hotelservice.servicie;


import com.baomidou.mybatisplus.extension.service.IService;
import com.demo.modules.hotelservice.domain.entity.HotelTag;

import java.util.List;
import java.util.Map;

public interface HotelTagService extends IService<HotelTag> {

    Map<Long, List<HotelTag>> getByHotelIds(List<Long> hotelIds);
}
