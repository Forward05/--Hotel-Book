package com.demo.modules.hotelservice.servicie;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.demo.modules.hotelservice.domain.dto.*;
import com.demo.modules.hotelservice.domain.entity.Hotel;
import com.demo.modules.hotelservice.domain.entity.HotelTag;
import com.demo.modules.hotelservice.domain.vo.HotelDetailsVO;
import com.demo.modules.hotelservice.domain.vo.HotelVO;

import java.util.List;
import java.util.Map;

public interface HotelAdminService extends  IService<Hotel> {
    /**
     * 酒店管理员查询酒店列表
     * @return
     */
    HotelDetailsVO queryHotel(Long hotelId);


    Boolean updateHotelInfo(Long hotelId, HotelUpdateDTO dto);

    boolean batchUpdateHotelTags(Long hotelId, List<TagDTO> dtos);

    Boolean batchUpdateHotelPolicy(Long hotelId, List<PoliciesDTO> dto);

    Boolean batchUpdateHotelFacility(Long hotelId, List<FacilitiesDTO> dto);

    boolean UpdateHotelAddress(Long hotelId, AddressDTO dto);
}
