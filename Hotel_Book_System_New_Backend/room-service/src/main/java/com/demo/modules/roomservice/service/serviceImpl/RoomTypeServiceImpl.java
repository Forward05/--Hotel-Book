package com.demo.modules.roomservice.service.serviceImpl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.demo.modules.commonapi.dto.RoomInventoryDTO;
import com.demo.modules.commoncore.utils.UserContext;
import com.demo.modules.roomservice.domain.dto.RoomTypeDTO;
import com.demo.modules.roomservice.domain.entity.RoomInventory;
import com.demo.modules.roomservice.domain.entity.RoomType;
import com.demo.modules.roomservice.mapper.RoomInventoryMapper;
import com.demo.modules.roomservice.mapper.RoomTypeMapper;
import com.demo.modules.roomservice.service.RoomInventoryService;
import com.demo.modules.roomservice.service.RoomTypeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;


@Slf4j
@Service
@RequiredArgsConstructor
public class RoomTypeServiceImpl extends ServiceImpl<RoomTypeMapper, RoomType> implements RoomTypeService {
    private final RedissonClient redissonClient;

    private final RabbitTemplate rabbitTemplate;

    private final RoomInventoryMapper roomInventoryMapper;

    private final RoomInventoryService roomInventoryService;

    private final RoomTypeMapper roomTypeMapper;

    private final String EXCHANGE_NAME = "hotel.topic";

    private final String ROUTING_KEY = "hotel.insert"; // 复用之前的同步逻辑

    /**
     * 新增房型并同步
     */
    @Transactional
    public boolean saveAndSync(RoomTypeDTO roomTypeDTO) {
        RoomType room = new RoomType();
        BeanUtil.copyProperties(roomTypeDTO, room, CopyOptions.create().ignoreNullValue());
        boolean saved = this.save(room);
        if (saved) {
            initInventory(room.getId(), roomTypeDTO.getTotalQuantity());
            sendSyncMessage(UserContext.getHotelId());
        }
        return saved;
    }

    /**
     * 更新房型并同步
     */
    @Transactional
    public boolean updateAndSync(RoomTypeDTO roomTypeDTO) {
        RoomType oldRoom = this.getById(roomTypeDTO.getId());
        if (oldRoom == null) {
            throw new RuntimeException("房型不存在或无权操作此房型");
        }
        BeanUtil.copyProperties(roomTypeDTO, oldRoom, CopyOptions.create().ignoreNullValue());
        boolean updated = this.updateById(oldRoom);
        if (updated) {
            sendSyncMessage(oldRoom.getHotelId());
        }
        return updated;
    }

    /**
     * 删除房型并同步
     */
    @Transactional
    public boolean deleteAndSync(Long id) {
        RoomType roomType = this.getById(id);
        boolean removed = this.removeById(id);
        if (removed && roomType != null) {
            sendSyncMessage(roomType.getHotelId());
        }
        return removed;
    }


    /**
     * 扣减库存逻辑
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deductStock(Long roomTypeId, LocalDate checkIn, LocalDate checkOut, Integer num) {
        // 1. 生成日期序列
        List<LocalDate> dates = checkIn.datesUntil(checkOut).collect(Collectors.toList());

        // 2. 分布式锁：保证同一房型的库存操作串行化
        RLock lock = redissonClient.getLock("lock:room:stock:" + roomTypeId);

        try {
            // 尝试加锁，等待5秒，持有10秒
            if (lock.tryLock(5, 10, TimeUnit.SECONDS)) {
                // 3. 业务校验：一次性查询这几天内所有日期的库存记录（前置检查）
                List<RoomInventory> inventories = roomInventoryMapper.selectList(
                        new LambdaQueryWrapper<RoomInventory>()
                                .eq(RoomInventory::getRoomTypeId, roomTypeId)
                                .in(RoomInventory::getCheckDate, dates)
                );
                if (inventories.size() < dates.size()) {
                    log.error("房型 {} 部分日期库存记录未生成", roomTypeId);
                    return false;
                }

                for (RoomInventory inv : inventories) {
                    if (inv.getAvailableQuantity() < num) {
                        log.warn("房型 {} 在日期 {} 库存不足", roomTypeId, inv.getCheckDate());
                        return false;
                    }
                }

                // 4. 调用底层原子服务执行真正的数据库 Update 操作
                roomInventoryService.deduct(roomTypeId, dates, num);
                return true;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("加锁异常", e);
        } catch (Exception e) {
            log.error("扣减库存失败", e);
            throw e; // 抛出异常触发表层事务回滚
        } finally {
            if (lock.isHeldByCurrentThread()) lock.unlock();
        }
        return false;
    }

    /**
     * 释放库存逻辑
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean releaseStock(Integer status,Long roomTypeId, LocalDate checkIn, LocalDate checkOut, Integer num) {
        List<LocalDate> dates = checkIn.datesUntil(checkOut).collect(Collectors.toList());
        try {
            roomInventoryService.release(status,roomTypeId, dates, num);
            return true;
        } catch (Exception e) {
            log.error("释放库存异常: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * 发送同步消息给 MQ
     */
    private void sendSyncMessage(Long hotelId) {
        // 发送 hotelId，使得ES 同步逻辑会自动去查最新的最低价
        rabbitTemplate.convertAndSend(EXCHANGE_NAME, ROUTING_KEY, hotelId);
    }

    /**
     * 获取酒店最低价
     */
    @Override
    public Map<Long, Double> getMinPricesByHotelIds(List<Long> hotelIds) {
        if (hotelIds == null || hotelIds.isEmpty()) {
            return Collections.emptyMap();
        }

        List<Map<String, Object>> list = this.baseMapper.selectMaps(new QueryWrapper<RoomType>()
                .select("hotel_id", "MIN(price) as minPrice")
                .in("hotel_id", hotelIds)
                .eq("status", 1)
                .groupBy("hotel_id"));

        return list.stream().collect(Collectors.toMap(
                m -> Long.valueOf(m.get("hotel_id").toString()),
                m -> Double.valueOf(m.get("minPrice").toString())
        ));
    }

    /**
     * 初始化库存
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void initInventory(Long roomTypeId, Integer totalQuantity) {
        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(30);

        List<RoomInventory> inventoryList = new ArrayList<>();
        for (LocalDate date = start; date.isBefore(end); date = date.plusDays(1)) {
            RoomInventory inv = new RoomInventory()
                    .setRoomTypeId(roomTypeId)
                    .setCheckDate(date)
                    .setTotalQuantity(totalQuantity)
                    .setAvailableQuantity(totalQuantity)
                    .setLockedQuantity(0);
            inventoryList.add(inv);
        }

        // 调用库存服务的批量保存方法，此时类型完全匹配
        roomInventoryService.saveOrUpdateBatch(inventoryList);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean confirmStock(Long roomTypeId, LocalDate checkIn, LocalDate checkOut, Integer num) {
        // 1. 生成日期序列 (左闭右开)
        List<LocalDate> dates = checkIn.datesUntil(checkOut).toList();

        try {
            for (LocalDate date : dates) {
                int rows = roomInventoryMapper.confirmDayStock(roomTypeId, date, num);
                if (rows == 0) {
                    log.error("库存确认失败！房型ID: {}, 日期: {}, 锁定库存不足", roomTypeId, date);
                    throw new RuntimeException("锁定库存异常，无法确认支付");
                }
            }
            return true;
        } catch (Exception e) {
            log.error("支付确认逻辑异常", e);
            throw e;
        }
    }

    @Override
    public List<RoomType> getRoomTypeList(Long hotelId) {
        return roomTypeMapper.selectList(new LambdaQueryWrapper<RoomType>()
                .eq(RoomType::getHotelId, hotelId));
    }

    @Override
    public List<RoomInventoryDTO> getTodayInventorySnapshot(Long hotelId) {
        return roomTypeMapper.getTodayInventorySnapshot(hotelId);
    }

}
