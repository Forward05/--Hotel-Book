package com.demo.modules.hotelservice.servicie;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.demo.modules.commoncore.utils.PageUtils;
import com.demo.modules.hotelservice.domain.dto.HotelUpdateDTO;
import com.demo.modules.hotelservice.domain.entity.Hotel;
import com.demo.modules.hotelservice.domain.vo.HotelDetailsVO;
import com.demo.modules.hotelservice.domain.vo.HotelVO;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface HotelService extends IService<Hotel> {
    HotelDetailsVO getHotelDetail(Long id, LocalDate checkIn, LocalDate checkOut);

    PageUtils getHotelPageList(Map<String, Object> params);

//    void updateHotel(HotelUpdateDTO dto);

    void deleteHotel(Long hotelId);

    Map<Long, String> getHotelNames(List<Long> hotelIds);

    Map<String, Object> getManagerDashboard(Long hotelId);

}
