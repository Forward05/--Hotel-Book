package com.demo.modules.hotelservice.servicie;

import com.baomidou.mybatisplus.extension.service.IService;
import com.demo.modules.hotelservice.domain.entity.HotelPolicy;

import java.util.List;
import java.util.Map;

public interface HotelPolicyService extends IService<HotelPolicy> {

    Map<Long, List<HotelPolicy>> getPoliciesByHotelIds(List<Long> hotelIds);
}
