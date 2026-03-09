package com.demo.modules.hotelservice.servicie.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.demo.modules.hotelservice.domain.entity.HotelImage;
import com.demo.modules.hotelservice.mapper.HotelImageMapper;
import com.demo.modules.hotelservice.servicie.HotelImageService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class HotelImageServiceImpl extends ServiceImpl<HotelImageMapper, HotelImage> implements HotelImageService {
    @Override
    public Map<Long, List<HotelImage>> getByHotelIds(List<Long> hotelIds) {
        List<HotelImage> images = baseMapper.selectList(new QueryWrapper<HotelImage>()
                .in("hotel_id", hotelIds));
        return images.stream()
                .collect(Collectors.groupingBy(HotelImage::getHotelId));
    }
}
