package com.demo.modules.hotelservice.servicie.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.demo.modules.commonapi.client.UserClient;
import com.demo.modules.commonapi.dto.ManagerCreateDTO;
import com.demo.modules.commoncore.domain.Result;
import com.demo.modules.commoncore.utils.PageUtils;
import com.demo.modules.hotelservice.domain.dto.HotelUpdateDTO;
import com.demo.modules.hotelservice.domain.entity.Hotel;
import com.demo.modules.hotelservice.domain.entity.HotelApply;
import com.demo.modules.hotelservice.mapper.HotelApplyMapper;
import com.demo.modules.hotelservice.mapper.HotelMapper;
import com.demo.modules.hotelservice.servicie.HotelSystemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class HotelSystemServiceImpl extends ServiceImpl<HotelMapper, Hotel> implements HotelSystemService {
    private final HotelMapper hotelMapper;

    private final HotelApplyMapper hotelApplyMapper;

    private final UserClient userClient;


    /**
     * 管理员审核逻辑
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean audit(Long applyId, boolean pass, String remark) {
        HotelApply apply = hotelApplyMapper.selectById(applyId);
        if (apply == null || apply.getStatus() != 0) throw new RuntimeException("申请单不存在或已被处理");

        if (pass) {
            // 1. 创建酒店实体 (hotel-service 内部表)
            Hotel hotel = new Hotel();
            hotel.setName(apply.getHotelName());
            hotel.setPhone(apply.getContactPhone());
            hotel.setStarLevel(5);
            hotel.setStatus(0);
            hotelMapper.insert(hotel);

            // 2. 准备 Feign 调用数据，请求 User-Service 创建账号
            ManagerCreateDTO createDTO = new ManagerCreateDTO();
            createDTO.setHotelId(hotel.getId());
            createDTO.setPhone(apply.getContactPhone());
            createDTO.setApplyUserId(apply.getUserId());

            Result res = userClient.initHotelManager(createDTO);
            if (res.getCode() != 200) throw new RuntimeException("创建管理账号失败: " + res.getMsg());

            apply.setStatus(1); // 审核通过

        } else {
            // 3. 驳回逻辑
            apply.setStatus(2);
            userClient.sendNotice(apply.getUserId(), "入驻申请驳回", "抱歉，您的申请未通过。原因：" + remark);
        }

        apply.setAdminRemark(remark);
        hotelApplyMapper.updateById(apply);
        userClient.sendNotice(apply.getUserId(), "您的入驻申请已同意", "恭喜您成为我们旗下的酒店管理员！");
        return true;
    }

    /**
     * 获取酒店申请列表
     */
    @Override
    public PageUtils getApplyPages(Map<String, Object> params) {
        long pageNum = PageUtils.getPageNum(params);
        long pageSize = PageUtils.getPageSize(params);

        Page<HotelApply> page = new Page<>(pageNum, pageSize);

        // 3. 构建查询条件
        LambdaQueryWrapper<HotelApply> queryWrapper = new LambdaQueryWrapper<>();

        // 4. 关键词搜索（酒店名称或联系电话）
        String keyword = (String) params.get("keyword");
        if (StringUtils.hasText(keyword)) {
            String searchKey = keyword.trim();
            queryWrapper.and(wrapper -> wrapper
                    .like(HotelApply::getHotelName, searchKey)
                    .or()
                    .like(HotelApply::getContactPhone, searchKey)
            );
        }

        // 5. 状态筛选
        Object statusObj = params.get("status");
        if (statusObj != null) {
            try {
                Integer status = Integer.parseInt(statusObj.toString());
                queryWrapper.eq(HotelApply::getStatus, status);
            } catch (NumberFormatException ignored) {
                // 忽略格式错误的参数
            }
        }

        // 6. 申请时间范围筛选（如果需要）
        Object startTimeObj = params.get("startTime");
        Object endTimeObj = params.get("endTime");
        if (startTimeObj != null) {
            try {
                LocalDateTime startTime = LocalDateTime.parse(startTimeObj.toString());
                queryWrapper.ge(HotelApply::getCreateTime, startTime);
            } catch (Exception ignored) {
                // 忽略格式错误的时间参数
            }
        }
        if (endTimeObj != null) {
            try {
                LocalDateTime endTime = LocalDateTime.parse(endTimeObj.toString());
                queryWrapper.le(HotelApply::getCreateTime, endTime);
            } catch (Exception ignored) {
                // 忽略格式错误的时间参数
            }
        }

        // 7. 排序方式
        Object sortByObj = params.get("sortBy");
        if (sortByObj != null) {
            try {
                Integer sortBy = Integer.parseInt(sortByObj.toString());
                if (sortBy == 1) {
                    // 申请时间最新
                    queryWrapper.orderByDesc(HotelApply::getCreateTime);
                } else if (sortBy == 2) {
                    // 申请时间最早
                    queryWrapper.orderByAsc(HotelApply::getCreateTime);
                } else {
                    // 默认按创建时间降序
                    queryWrapper.orderByDesc(HotelApply::getCreateTime);
                }
            } catch (NumberFormatException e) {
                // 如果排序参数格式错误，使用默认排序
                queryWrapper.orderByDesc(HotelApply::getCreateTime);
            }
        } else {
            // 默认按创建时间降序
            queryWrapper.orderByDesc(HotelApply::getCreateTime);
        }

        // 8. 执行分页查询
        Page<HotelApply> resultPage = hotelApplyMapper.selectPage(page, queryWrapper);

        // 9. 返回PageUtils对象
        return new PageUtils(resultPage);
    }
}
