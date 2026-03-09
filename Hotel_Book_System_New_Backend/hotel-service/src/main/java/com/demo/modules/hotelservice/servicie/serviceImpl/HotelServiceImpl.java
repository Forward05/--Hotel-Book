package com.demo.modules.hotelservice.servicie.serviceImpl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.demo.modules.commonapi.client.OrderClient;
import com.demo.modules.commonapi.client.ReviewClient;
import com.demo.modules.commonapi.client.RoomClient;
import com.demo.modules.commonapi.dto.OrderSummaryDTO;
import com.demo.modules.commonapi.dto.ReviewStatsDTO;
import com.demo.modules.commonapi.dto.RoomInventoryDTO;
import com.demo.modules.commonapi.vo.RoomTypeVO;
import com.demo.modules.commoncore.domain.Result;
import com.demo.modules.commoncore.utils.PageUtils;
import com.demo.modules.hotelservice.config.RabbitMqConfig;
import com.demo.modules.hotelservice.domain.dto.HotelUpdateDTO;
import com.demo.modules.hotelservice.domain.dto.SearchDTO;
import com.demo.modules.hotelservice.domain.entity.*;
import com.demo.modules.hotelservice.domain.vo.HotelDetailsVO;
import com.demo.modules.hotelservice.domain.vo.HotelVO;
import com.demo.modules.hotelservice.mapper.HotelAddressMapper;
import com.demo.modules.hotelservice.mapper.HotelMapper;
import com.demo.modules.hotelservice.servicie.*;
import com.demo.modules.hotelservice.servicie.esService.HotelSearchService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy; // 必须是这个
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class HotelServiceImpl extends ServiceImpl<HotelMapper, Hotel> implements HotelService {

    @Lazy
    private final HotelPolicyService hotelPolicyService;

    private final HotelImageService hotelImageService;

    private final HotelTagService hotelTagService;

    private final HotelFacilityService hotelFacilityService;

    private final HotelAddressMapper hotelAddressMapper;

    private final RabbitTemplate rabbitTemplate;

    private final RoomClient roomClient;

    private final HotelMapper hotelMapper;

    private final OrderClient orderClient;

    private final ReviewClient reviewClient;

    private final HotelSearchService hotelSearchService;

    @Override
    public HotelDetailsVO getHotelDetail(Long id, LocalDate checkIn, LocalDate checkOut) {
        // 1. 获取酒店基本信息 (这部分可以保留缓存逻辑)
        Hotel hotel = baseMapper.selectById(id);
        if (hotel == null) throw new RuntimeException("酒店不存在");

        HotelDetailsVO result = new HotelDetailsVO();
        BeanUtils.copyProperties(hotel, result);

        // 2. 装配关联信息 (图片、设施、房型列表等)
        assembleSingleHotelRelation(result);

        // 3. 核心：获取并注入房型实时库存
        Result stockResult = roomClient.getRoomStock(id, checkIn, checkOut);
        if (stockResult.getCode() == 200) {
            Map<Long, Integer> stockMap = (Map<Long, Integer>) stockResult.getData();
            System.out.println("注入房型实时库存：" + stockMap);
            if (result.getRoomTypes() != null) {

                result.getRoomTypes().forEach(room -> {
                    String roomIdKey = String.valueOf(room.getId());
                    Object stockObj = stockMap.get(roomIdKey);

                    Integer stock = 0;
                    if (stockObj != null) {
                        stock = Integer.parseInt(stockObj.toString());
                    }

                    System.out.println("房型ID: " + room.getId() + " 匹配到的库存: " + stock);
                    room.setAvailableStock(stock);
                });
            }
        }

        return result;
    }

    @Override
    @Cacheable(value = "hotels", key = "#params.hashCode()", unless = "#result == null")
    public PageUtils getHotelPageList(Map<String, Object> params) {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        SearchDTO searchDTO = mapper.convertValue(params, SearchDTO.class);

        LambdaQueryWrapper<Hotel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Hotel::getStatus, 1);

        if (searchDTO.getCheckIn() != null && searchDTO.getCheckOut() != null) {
            // 1. 调用 room-service 获取有房的酒店 ID 列表
            List<Long> availableHotelIds = (List<Long>) roomClient.getAvailableHotelIds(
                    searchDTO.getCheckIn(), searchDTO.getCheckOut()).getData();

            if (CollectionUtils.isEmpty(availableHotelIds)) {
                return new PageUtils(0, searchDTO.getSize(), searchDTO.getPage(), Collections.emptyList());
            }

            // 2. 将 ID 列表加入查询条件
            queryWrapper.in(Hotel::getId, availableHotelIds);
        }

        // 1. 基础筛选
        queryWrapper.like(StringUtils.hasText(searchDTO.getKeyword()), Hotel::getName, searchDTO.getKeyword())
                .eq(searchDTO.getStarLevel() != null, Hotel::getStarLevel, searchDTO.getStarLevel())
                .ge(searchDTO.getMinScore() != null, Hotel::getScore, searchDTO.getMinScore());

        // 2. 价格区间（直接对冗余字段操作，速度极快）
        queryWrapper.ge(searchDTO.getMinPrice() != null, Hotel::getLowestPrice, searchDTO.getMinPrice())
                .le(searchDTO.getMaxPrice() != null, Hotel::getLowestPrice, searchDTO.getMaxPrice());

        // 3. 排序逻辑
        if (searchDTO.getSortBy() != null) {
            switch (searchDTO.getSortBy()) {
                case 1:
                    queryWrapper.orderByAsc(Hotel::getLowestPrice);
                    break; // 价格升序
                case 2:
                    queryWrapper.orderByDesc(Hotel::getLowestPrice);
                    break; // 价格降序
                case 4:
                    queryWrapper.orderByDesc(Hotel::getScore);
                    break; // 评分降序
                default:
                    queryWrapper.orderByDesc(Hotel::getId);
            }
        }

        // 4. 执行分页
        Page<Hotel> page = new Page<>(searchDTO.getPage(), searchDTO.getSize());
        IPage<Hotel> hotelIPage = baseMapper.selectPage(page, queryWrapper);

        // 5. 组装 VO（将 Hotel 转为 HotelDetailsVO）
        List<HotelVO> voList = hotelIPage.getRecords().stream().map(h -> {
            HotelVO vo = new HotelVO();
            BeanUtils.copyProperties(h, vo);
            vo.setId(h.getId().toString());
            return vo;
        }).collect(Collectors.toList());

        return new PageUtils(hotelIPage.getTotal(), hotelIPage.getSize(), hotelIPage.getCurrent(), voList);
    }


    @Override
    public void deleteHotel(Long hotelId) {
        this.removeById(hotelId);
        // 发送删除消息
        rabbitTemplate.convertAndSend(RabbitMqConfig.HOTEL_EXCHANGE,
                RabbitMqConfig.DELETE_ROUTING_KEY,
                hotelId);
    }

    protected void assembleSingleHotelRelation(HotelDetailsVO hotelVO) {
        Long hotelId = hotelVO.getId();
        System.out.println("hotelId: " + hotelId);

        // 1. 地址：直接查单条，不再用 List 和 Map
        HotelAddress address = hotelAddressMapper.selectOne(
                new LambdaQueryWrapper<HotelAddress>().eq(HotelAddress::getHotelId, hotelId));
        if (address != null) {
            hotelVO.setAddress(copyProperties(address, HotelDetailsVO.AddressVO.class));
        }

        // 2. 图片/标签/设施/政策：依然建议调 Service，但只传一个 ID
        // 如果 Service 只有批量接口，那就传 Collections.singletonList(hotelId)
        List<Long> ids = Collections.singletonList(hotelId);

        hotelVO.setImages(convertList(hotelImageService.getByHotelIds(ids).get(hotelId), HotelDetailsVO.ImageVO.class));
        hotelVO.setTags(convertList(hotelTagService.getByHotelIds(ids).get(hotelId), HotelDetailsVO.TagVO.class));
        hotelVO.setFacilities(convertList(hotelFacilityService.getByHotelIds(ids).get(hotelId), HotelDetailsVO.FacilityVO.class));
        hotelVO.setPolicies(convertList(hotelPolicyService.getPoliciesByHotelIds(ids).get(hotelId), HotelDetailsVO.PolicyVO.class));

        // 3. 房型：核心变动
        // 既然是详情页，直接通过 Feign 或 Service 拿到这个酒店的所有房型
        List<RoomTypeVO> rooms = roomClient.getRoomTypeList(hotelId);

        hotelVO.setRoomTypes(rooms);

        // 4. 计算起步价
        if (rooms != null && !rooms.isEmpty()) {
            double minPrice = rooms.stream().mapToDouble(RoomTypeVO::getPrice).min().orElse(0.0);
            hotelVO.setLowestPrice(minPrice);
        }
    }

    @Override
    public Map<Long, String> getHotelNames(List<Long> hotelIds) {
        // 1. 判空处理
        if (CollectionUtils.isEmpty(hotelIds)) {
            return Collections.emptyMap();
        }

        // 2. 批量查询酒店信息
        // 建议使用 .select() 仅查询 id 和 name 字段，减少数据库 I/O 压力
        List<Hotel> hotels = this.list(new LambdaQueryWrapper<Hotel>()
                .in(Hotel::getId, hotelIds)
                .select(Hotel::getId, Hotel::getName));

        // 3. 转化为 Map<Id, Name>
        return hotels.stream().collect(Collectors.toMap(
                Hotel::getId,
                Hotel::getName,
                (existing, replacement) -> existing // 避免 ID 重复导致的报错
        ));
    }

    /**
     * 通用列表转换工具
     */
    private <T, R> List<R> convertList(List<T> sourceList, Class<R> targetClass) {
        if (sourceList == null || sourceList.isEmpty()) return Collections.emptyList();
        return sourceList.stream().map(item -> {
            try {
                R target = targetClass.getDeclaredConstructor().newInstance();
                BeanUtils.copyProperties(item, target);
                return target;
            } catch (Exception e) {
                return null;
            }
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    /**
     * 单个对象转换工具
     */
    private <R> R copyProperties(Object source, Class<R> targetClass) {
        try {
            R target = targetClass.getDeclaredConstructor().newInstance();
            BeanUtils.copyProperties(source, target);
            return target;
        } catch (Exception e) {
            return null;
        }
    }


    /**
     * 获取酒店管理员仪表盘数据
     */
    public Map<String, Object> getManagerDashboard(Long hotelId) {
        // 使用线程安全的 ConcurrentHashMap 存储数据，防止多线程写入冲突
        Map<String, Object> dashboard = new ConcurrentHashMap<>();

        // 1. 本地获取酒店基本信息（非阻塞）
        dashboard.put("hotelInfo", hotelMapper.selectById(hotelId));

        // 2. 创建异步任务
        // 任务 A: 房间库存
        CompletableFuture<Void> roomTask = CompletableFuture.runAsync(() -> {
            try {
                Result res = roomClient.getInventoryStats(hotelId);
                Object data = res != null ? res.getData() : null;
                // ✅ 关键修复：确保放入 map 的 value 不为 null
                dashboard.put("roomStats", data != null ? data : new ArrayList<>());
            } catch (Exception e) {
                log.error("Room-Service 调用失败", e);
                dashboard.put("roomStats", new ArrayList<>());
            }
        });

        // 任务 B: 订单经营数据
        CompletableFuture<Void> orderTask = CompletableFuture.runAsync(() -> {
            try {
                Result res = orderClient.getOrderSummary(hotelId);
                Object data = res != null ? res.getData() : null;
                dashboard.put("orderStats", data != null ? data : new HashMap<>());
            } catch (Exception e) {
                log.error("Order-Service 调用失败", e);
                dashboard.put("orderStats", new HashMap<>());
            }
        });

        // 任务 C: 评价统计数据
        CompletableFuture<Void> reviewTask = CompletableFuture.runAsync(() -> {
            try {
                Result res = reviewClient.getReviewStats(hotelId);
                Object data = res != null ? res.getData() : null;
                dashboard.put("reviewStats", data != null ? data : new HashMap<>());
            } catch (Exception e) {
                log.error("Review-Service 调用失败", e);
                dashboard.put("reviewStats", new HashMap<>());
            }
        });

        // 3. 组合任务：等待所有请求完成，设置总超时时间为 5 秒
        try {
            CompletableFuture.allOf(roomTask, orderTask, reviewTask).get(5, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("Dashboard 并行查询部分超时，已返回现有数据");
        }

        return dashboard;
    }
}
