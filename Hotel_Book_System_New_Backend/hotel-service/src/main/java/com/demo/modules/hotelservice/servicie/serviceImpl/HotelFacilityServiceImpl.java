package com.demo.modules.hotelservice.servicie.serviceImpl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.demo.modules.hotelservice.domain.entity.HotelFacility;
import com.demo.modules.hotelservice.mapper.HotelFacilityMapper;
import com.demo.modules.hotelservice.servicie.HotelFacilityService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class HotelFacilityServiceImpl extends ServiceImpl<HotelFacilityMapper, HotelFacility> implements HotelFacilityService {
    @Override
    public Map<Long, List<HotelFacility>> getByHotelIds(List<Long> hotelIds) {
        List<HotelFacility> facilities=baseMapper.selectList(new QueryWrapper<HotelFacility>()
                .in("hotel_id", hotelIds));
        return facilities.stream()
                .collect(Collectors.groupingBy(HotelFacility::getHotelId));
    }
}
