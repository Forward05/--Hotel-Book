package com.demo.modules.hotelservice.servicie;

import com.baomidou.mybatisplus.extension.service.IService;
import com.demo.modules.hotelservice.domain.entity.HotelImage;

import java.util.List;
import java.util.Map;

public interface HotelImageService extends IService<HotelImage> {
    Map<Long, List<HotelImage>> getByHotelIds(List<Long> hotelIds);
}
