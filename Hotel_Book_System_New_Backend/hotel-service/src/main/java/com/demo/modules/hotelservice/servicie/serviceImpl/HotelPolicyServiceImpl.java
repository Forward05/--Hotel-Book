package com.demo.modules.hotelservice.servicie.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.demo.modules.hotelservice.domain.entity.HotelPolicy;
import com.demo.modules.hotelservice.mapper.HotelPolicyMapper;
import com.demo.modules.hotelservice.servicie.HotelPolicyService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class HotelPolicyServiceImpl extends ServiceImpl<HotelPolicyMapper, HotelPolicy> implements HotelPolicyService {

    @Override
    public Map<Long, List<HotelPolicy>> getPoliciesByHotelIds(List<Long> hotelIds) {
        List<HotelPolicy> policies = baseMapper.selectList(new QueryWrapper<HotelPolicy>()
                .in("hotel_id", hotelIds));
        // 按酒店ID分组
        return policies.stream()
                .collect(Collectors.groupingBy(HotelPolicy::getHotelId));
    }
}
