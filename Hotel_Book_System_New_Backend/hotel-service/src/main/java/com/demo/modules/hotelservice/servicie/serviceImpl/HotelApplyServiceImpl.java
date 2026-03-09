package com.demo.modules.hotelservice.servicie.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.demo.modules.commonapi.client.UserClient;
import com.demo.modules.commoncore.domain.Result;
import com.demo.modules.hotelservice.domain.dto.HotelApplyDTO;
import com.demo.modules.hotelservice.domain.entity.HotelApply;
import com.demo.modules.hotelservice.mapper.HotelApplyMapper;
import com.demo.modules.hotelservice.mapper.HotelMapper;
import com.demo.modules.hotelservice.servicie.HotelApplyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class HotelApplyServiceImpl extends ServiceImpl<HotelApplyMapper, HotelApply> implements HotelApplyService {

    private final HotelApplyMapper hotelApplyMapper;

    private final HotelMapper hotelMapper;

    private final UserClient userClient; // 注入Feign客户端

    @Override
    public void submitApply(Long userId, HotelApplyDTO dto) {
        // 1. 校验是否已有待审核申请，防止重复提交
        Long count = hotelApplyMapper.selectCount(new QueryWrapper<HotelApply>()
                .eq("user_id", userId).eq("status", 0));
        if (count > 0) throw new RuntimeException("您已有申请在处理中，请勿重复提交");

        // 2. 封装并保存申请单
        HotelApply apply = new HotelApply();
        apply.setUserId(userId);
        apply.setHotelName(dto.getHotelName());
        apply.setHotelType(dto.getHotelType());
        apply.setStarLevel(dto.getStarLevel());
        apply.setAddress(dto.getAddress());
        apply.setRoomCount(dto.getRoomCount());
        apply.setContactName(dto.getContactName());
        apply.setContactPhone(dto.getContactPhone());
        apply.setEmail(dto.getEmail());
        apply.setLicenseUrl(dto.getLicenseUrl());
        apply.setRemark(dto.getRemark());
        apply.setStatus(HotelApply.Status.PENDING.getCode());

        hotelApplyMapper.insert(apply);

        // 3. 通知超级管理员，可以调用 userClient 发送系统消息
        userClient.sendNotice(1L, "新店入驻提醒", "收到新的酒店申请：" + dto.getHotelName());
    }
}
