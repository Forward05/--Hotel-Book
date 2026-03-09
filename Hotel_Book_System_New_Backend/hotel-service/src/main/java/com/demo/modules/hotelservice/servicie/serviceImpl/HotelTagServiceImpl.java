package com.demo.modules.hotelservice.servicie.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.demo.modules.hotelservice.domain.entity.HotelTag;
import com.demo.modules.hotelservice.mapper.HotelTagMapper;
import com.demo.modules.hotelservice.servicie.HotelTagService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class HotelTagServiceImpl extends ServiceImpl<HotelTagMapper, HotelTag> implements HotelTagService {

    @Override
    public Map<Long, List<HotelTag>> getByHotelIds(List<Long> hotelIds) {
        List<HotelTag> tags = baseMapper.selectList(new QueryWrapper<HotelTag>()
                .in("hotel_id", hotelIds));
        return tags.stream()
                .collect(Collectors.groupingBy(HotelTag::getHotelId));
    }
}
