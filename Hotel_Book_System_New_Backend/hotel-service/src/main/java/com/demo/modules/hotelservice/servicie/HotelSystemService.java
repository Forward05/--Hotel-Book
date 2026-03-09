package com.demo.modules.hotelservice.servicie;

import com.baomidou.mybatisplus.extension.service.IService;
import com.demo.modules.commoncore.utils.PageUtils;
import com.demo.modules.hotelservice.domain.entity.Hotel;

import java.util.Map;

public interface HotelSystemService extends IService<Hotel> {
    boolean  audit(Long applyId, boolean pass, String remark);

    PageUtils getApplyPages(Map<String, Object> params);
}
