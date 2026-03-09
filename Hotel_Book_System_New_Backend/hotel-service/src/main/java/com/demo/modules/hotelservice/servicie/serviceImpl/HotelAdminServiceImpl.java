package com.demo.modules.hotelservice.servicie.serviceImpl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.demo.modules.commoncore.utils.PageUtils;
import com.demo.modules.commoncore.utils.UserContext;
import com.demo.modules.hotelservice.domain.dto.*;
import com.demo.modules.hotelservice.domain.entity.*;
import com.demo.modules.hotelservice.domain.vo.HotelDetailsVO;

import com.demo.modules.hotelservice.mapper.*;
import com.demo.modules.hotelservice.servicie.HotelAdminService;
import com.demo.modules.hotelservice.servicie.HotelPolicyService;
import com.demo.modules.hotelservice.servicie.HotelService;
import com.demo.modules.hotelservice.servicie.esService.HotelSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class HotelAdminServiceImpl extends ServiceImpl<HotelMapper, Hotel> implements HotelAdminService {

    private final HotelMapper hotelMapper;

    private final HotelTagMapper hotelTagMapper;

    private final HotelPolicyService hotelPolicyService;

    private final HotelFacilityMapper hotelFacilityMapper;
    private final HotelSearchService hotelSearchService; // 处理 ES 同步
    private final HotelServiceImpl hotelServiceImpl;
    private final HotelAddressMapper hotelAddressMapper;

    @Override
    public HotelDetailsVO queryHotel(Long currentHotelId) {
        Hotel hotel = baseMapper.selectById(currentHotelId);
        if (hotel == null) {
            throw new RuntimeException("酒店不存在");
        }

        HotelDetailsVO result = new HotelDetailsVO();
        BeanUtils.copyProperties(hotel, result);

        hotelServiceImpl.assembleSingleHotelRelation(result);

        return result;
    }

    @Override
    public Boolean updateHotelInfo(Long hotelId, HotelUpdateDTO dto) {
        Hotel hotel = baseMapper.selectById(hotelId);
        if (hotel == null) {
            throw new RuntimeException("酒店不存在");
        }
        BeanUtil.copyProperties(dto, hotel);
        if (hotelMapper.updateById(hotel) > 0) {
            return true;
        }
        return false;
    }

    @Override
    @Transactional
    public boolean batchUpdateHotelTags(Long hotelId, List<TagDTO> dtos) {
        // 1. 获取数据库中已有的标签
        List<HotelTag> existingTags = hotelTagMapper.selectList(
                new LambdaQueryWrapper<HotelTag>().eq(HotelTag::getHotelId, hotelId));

        // 提取出已有标签的名字集合
        Set<String> existingNames = existingTags.stream()
                .map(HotelTag::getTagName).collect(Collectors.toSet());

        // 2. 获取前端传来的标签名字集合（去重、去空）
        Set<String> newNames = dtos.stream()
                .map(TagDTO::getTagName)
                .filter(StringUtils::hasText)
                .collect(Collectors.toSet());

        // 3. 计算需要删除的：数据库有，但前端传来的没有
        List<Long> idsToDelete = existingTags.stream()
                .filter(tag -> !newNames.contains(tag.getTagName()))
                .map(HotelTag::getId)
                .collect(Collectors.toList());
        if (!idsToDelete.isEmpty()) {
            hotelTagMapper.deleteBatchIds(idsToDelete);
        }

        // 4. 计算需要新增的：前端传来有，但数据库没有
        List<HotelTag> tagsToAdd = newNames.stream()
                .filter(name -> !existingNames.contains(name))
                .map(name -> {
                    HotelTag tag = new HotelTag();
                    tag.setTagName(name);
                    tag.setHotelId(hotelId);
                    return tag;
                }).collect(Collectors.toList());

        for (HotelTag tag : tagsToAdd) {
            hotelTagMapper.insert(tag);
        }

        log.info("酒店 {} 标签更新完成：删除 {} 个，新增 {} 个", hotelId, idsToDelete.size(), tagsToAdd.size());
        return true;
    }

    @Override
    @Transactional
    public Boolean batchUpdateHotelPolicy(Long hotelId, List<PoliciesDTO> dtos) {
        hotelPolicyService.remove(new LambdaQueryWrapper<HotelPolicy>().eq(HotelPolicy::getHotelId, hotelId));

        if (dtos == null || dtos.isEmpty()) return true;

        List<HotelPolicy> list = dtos.stream().map(dto -> {
            HotelPolicy p = new HotelPolicy();
            p.setHotelId(hotelId);
            p.setPolicyType(dto.getPolicyType());
            p.setPolicyName(dto.getPolicyName());
            p.setPolicyContent(dto.getPolicyContent());
            return p;
        }).collect(Collectors.toList());

        // 使用 hotelPolicyService 提供的批量保存方法
        return hotelPolicyService.saveBatch(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class) // 开启事务
    public Boolean batchUpdateHotelFacility(Long hotelId, List<FacilitiesDTO> dtos) {
        // 1. 获取数据库中该酒店现有的所有设施
        List<HotelFacility> existingFacilities = hotelFacilityMapper.selectList(
                new LambdaQueryWrapper<HotelFacility>().eq(HotelFacility::getHotelId, hotelId));

        // 2. 将现有设施转为 Map，方便对比 (Key: 设施名称, Value: 设施对象)
        Map<String, HotelFacility> existingMap = existingFacilities.stream()
                .collect(Collectors.toMap(HotelFacility::getFacilityName, f -> f));

        // 3. 处理前端传来的 DTO，去重并过滤空值
        Set<String> newNames = dtos == null ? new HashSet<>() : dtos.stream()
                .map(FacilitiesDTO::getFacilityName)
                .filter(StringUtils::hasText)
                .collect(Collectors.toSet());

        // 4. 计算需要删除的：数据库有，但前端没传的
        List<Long> idsToDelete = existingFacilities.stream()
                .filter(f -> !newNames.contains(f.getFacilityName()))
                .map(HotelFacility::getId)
                .collect(Collectors.toList());
        if (!idsToDelete.isEmpty()) {
            hotelFacilityMapper.deleteBatchIds(idsToDelete);
        }

        // 5. 计算需要新增或更新的
        for (FacilitiesDTO dto : dtos) {
            if (!StringUtils.hasText(dto.getFacilityName())) continue;

            String name = dto.getFacilityName();
            if (existingMap.containsKey(name)) {
                // 场景 A：如果名字已存在，检查描述是否有变化，有变化则更新描述
                HotelFacility existing = existingMap.get(name);
                if (!Objects.equals(existing.getFacilityDes(), dto.getFacilityDes())) {
                    existing.setFacilityDes(dto.getFacilityDes());
                    hotelFacilityMapper.updateById(existing);
                }
            } else {
                // 场景 B：名字不存在，执行新增
                HotelFacility newFacility = new HotelFacility();
                newFacility.setHotelId(hotelId);
                newFacility.setFacilityName(name);
                newFacility.setFacilityDes(dto.getFacilityDes());
                hotelFacilityMapper.insert(newFacility);
            }
        }

        log.info("酒店设施更新成功，酒店ID: {}, 总计: {} 个", hotelId, newNames.size());
        return true;
    }

    @Override
    public boolean UpdateHotelAddress(Long hotelId, AddressDTO dto) {
        Hotel hotel = this.getById(hotelId);
        if(hotel==null){
            throw new RuntimeException("酒店不存在");
        }
        HotelAddress address=hotelAddressMapper.selectById(hotelId);
        BeanUtil.copyProperties(dto,address, CopyOptions.create().setIgnoreNullValue(true));

        if(hotelAddressMapper.updateById(address)>0){
            return true;
        }
        return false;
    }


}

