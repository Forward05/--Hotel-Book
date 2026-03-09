package com.demo.modules.orderservice.service.serviceImpl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.demo.modules.commonapi.client.HotelClient;
import com.demo.modules.commonapi.client.ReviewClient;
import com.demo.modules.commonapi.dto.DailyRevenueDTO;
import com.demo.modules.commonapi.dto.OrderItemDTO;
import com.demo.modules.commonapi.dto.OrderSummaryDTO;
import com.demo.modules.commoncore.utils.UserContext;
import com.demo.modules.commoncore.domain.Result;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.demo.modules.commonapi.client.RoomClient;
import com.demo.modules.commonapi.vo.RoomDetailVO;
import com.demo.modules.orderservice.config.OrderDelayMqConfig;
import com.demo.modules.orderservice.domain.dto.OrderRequestDTO;
import com.demo.modules.orderservice.domain.entity.Order;
import com.demo.modules.orderservice.domain.entity.OrderItem;
import com.demo.modules.orderservice.domain.vo.HotelDashboardVO;
import com.demo.modules.orderservice.domain.vo.OrderVO;
import com.demo.modules.orderservice.mapper.OrderItemMapper;
import com.demo.modules.orderservice.mapper.OrderMapper;
import com.demo.modules.orderservice.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {
    private final RoomClient roomClient;

    private final HotelClient hotelClient;

    private final ReviewClient reviewClient;

    private final OrderItemMapper orderItemMapper;

    private final OrderMapper orderMapper;

    private final RabbitTemplate rabbitTemplate;

    private final ObjectMapper objectMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createOrder(OrderRequestDTO dto) {
        log.info("当前下单用户 ID: {}", UserContext.getUserId());
        // 1. 远程调用 room-service 预扣库存
        Result roomResult = roomClient.deductStock(
                dto.getRoomTypeId(),
                dto.getQuantity(),
                dto.getCheckInDate().toString(),
                dto.getCheckOutDate().toString()
        );

        if (roomResult.getCode() != 200) {
            throw new RuntimeException("下单失败：" + roomResult.getMsg());
        }
        System.out.println(roomResult.getData());
        RoomDetailVO roomDetail = objectMapper.convertValue(
                roomResult.getData(),
                RoomDetailVO.class
        );
        System.out.println("创建订单时扣减房间数量返回值：" + roomDetail);

        // 2. 生成订单主表
        String orderNo = IdUtil.getSnowflake().nextIdStr(); // 生成全局唯一订单号s
        Order order = new Order();
        BeanUtil.copyProperties(dto, order);
        order.setHotelId(roomDetail.getHotelId());
        order.setOrderNo(orderNo);
        order.setUserId(dto.getUserId()); // 从 ThreadLocal 获取当前登录用户ID
        order.setStatus(1); // 1-待支付

        // 计算总价 (单价 * 数量 * 天数)
        long days = ChronoUnit.DAYS.between(dto.getCheckInDate(), dto.getCheckOutDate());
        double totalAmount = roomDetail.getPrice() * dto.getQuantity() * (days <= 0 ? 1 : days);
        order.setTotalAmount(totalAmount);
        order.setActualAmount(totalAmount); // TODO这里可以后续加入优惠券逻辑

        this.save(order);

        // 3. 生成订单项 (Snapshot 快照数据)
        OrderItem item = new OrderItem();
        item.setOrderId(order.getId());
        item.setRoomTypeId(dto.getRoomTypeId());
        item.setRoomTypeName(roomDetail.getName()); // 冗余房型名称
        item.setQuantity(dto.getQuantity());
        item.setPrice(roomDetail.getPrice());
        item.setSubtotalAmount(totalAmount);
        item.setCheckInDate(dto.getCheckInDate());
        item.setCheckOutDate(dto.getCheckOutDate());
        orderItemMapper.insert(item);

        // 4. 发送延迟消息（10分钟自动取消）
        sendDelayMessage(order.getId());

        log.info("订单创建成功: {}", orderNo);
        log.info("订单创建成功: {}", order);
        return orderNo;
    }

    @Override
    public IPage<OrderVO> getUserOrderPage(long pageNum, long pageSize, Long userId, Integer status) {
        // 1. 原有的分页查询逻辑
        Page<Order> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId);

        if (status != null && status != 0)
            wrapper.eq(Order::getStatus, status);
        wrapper.orderByDesc(Order::getCreateTime);
        IPage<Order> orderPage = this.page(page, wrapper);

        // 2. 提取当前页的订单 ID
        List<Long> orderIds = orderPage.getRecords().stream()
                .map(Order::getId)
                .collect(Collectors.toList());
        System.out.println(">>>>>> 准备调用 Feign, 订单 ID 数量: " + orderIds.size()); // 加这行
        // 3. 远程调用评价服务获取已评价 ID 集合
        Set<Long> reviewedIds = new HashSet<>();
        if (!orderIds.isEmpty()) {
            try {
                System.out.println(">>>>>> 正在发起请求..."); // 加这行
                Result result = reviewClient.getReviewedIds(orderIds);
                System.out.println(">>>>>> 请求结束，结果码: " + result.getCode()); // 加这行
                if (result.getCode() == 200) {
                    log.info("调用评价服务成功，返回已评价 ID 集合: {}", result.getData());
                    List<Object> dataList = (List<Object>) result.getData();
                    reviewedIds = dataList.stream()
                            .map(id -> Long.valueOf(id.toString())) // 确保 ID 是 Long 类型
                            .collect(Collectors.toSet());
                }
            } catch (Exception e) {
                log.error("调用评价服务失败，默认显示未评价", e);
            }
        }

        // 4. 数据聚合转换
        Set<Long> finalReviewedIds = reviewedIds;
        return orderPage.convert(order -> {
            OrderVO vo = new OrderVO();
            BeanUtils.copyProperties(order, vo);
            // 判断是否在返回的集合中
            vo.setHasReview(finalReviewedIds != null && finalReviewedIds.contains(order.getId()));
            Map<Long, String> hotelNames = hotelClient.getHotelNames(Collections.singletonList(order.getHotelId()));
            vo.setHotelName(hotelNames.get(order.getHotelId()));
            return vo;
        });
    }

    @Override
    public OrderVO getOrderByNo(String orderNo) {
        Order order = orderMapper.selectOne(new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo));
        OrderVO vo = new OrderVO();
        BeanUtils.copyProperties(order, vo);
        Map<Long, String> hotelNames = hotelClient.getHotelNames(Collections.singletonList(order.getHotelId()));
        vo.setHotelName(hotelNames.get(order.getHotelId()));
        return vo;

    }

    @Override
    public Map<Long, OrderItemDTO> getItemForReview(List<Long> orderIds) {
        // 1. 防御性编程：如果传入列表为空，直接返回空 Map，避免数据库报错
        if (CollectionUtils.isEmpty(orderIds)) {
            return Collections.emptyMap();
        }

        // 2. 批量查询数据库 (使用 IN 查询)
        // 假设一个订单对应一个 OrderItem（或者只取评价需要的那一个）
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>()
                        .in(OrderItem::getOrderId, orderIds)
        );

        // 3. 将结果转化为 Map<OrderId, OrderItemDTO>
        return items.stream().map(item -> {
            OrderItemDTO dto = new OrderItemDTO();
            BeanUtils.copyProperties(item, dto);
            return dto;
        }).collect(Collectors.toMap(
                OrderItemDTO::getOrderId,
                dto -> dto,
                (existing, replacement) -> existing
        ));
    }


    private void sendDelayMessage(Long orderId) {
        rabbitTemplate.convertAndSend(
                OrderDelayMqConfig.ORDER_DELAY_EXCHANGE,
                OrderDelayMqConfig.ORDER_DELAY_ROUTING_KEY,
                orderId,
                message -> {
                    // TODO 记得更改延迟时间
                    // 先设置设置延迟时间为 1 分钟
                    message.getMessageProperties().setHeader("x-delay", 10 * 60 * 1000);
                    return message;
                }
        );
    }


    //今日概览统计
    @Override
    public HotelDashboardVO.TodaySnapshot getTodaySnapshot(Long hotelId) {
        HotelDashboardVO.TodaySnapshot snapshot = new HotelDashboardVO.TodaySnapshot();

        // 统计今日已支付订单总额 (SQL: SUM(actual_amount) WHERE status = 2 AND create_time = today)
        Double revenue = baseMapper.getSumRevenue(hotelId, LocalDate.now());
        snapshot.setTodayRevenue(revenue != null ? revenue : 0.0);

        // 统计今日订单数 (MyBatis-Plus Lambda 方式)
        Long count = this.lambdaQuery()
                .eq(Order::getHotelId, hotelId)
                .ge(Order::getCreateTime, LocalDate.now())
                .count();
        snapshot.setTodayOrders(count.intValue());

        // 实时出租率：已占用房间数 / 酒店总房间数
        // 需要调用 RoomService 获取该酒店房态
        return snapshot;
    }

    //近 15 日营收走势 (用于折线图)
    @Override
    public List<HotelDashboardVO.ChartData> getRevenueTrend(Long hotelId) {
        QueryWrapper<Order> wrapper = new QueryWrapper<>();
        wrapper.select("DATE_FORMAT(create_time, '%m-%d') as name", "SUM(actual_amount) as value")
                .eq("hotel_id", hotelId)
                .eq("status", 2) // 已支付
                .ge("create_time", LocalDate.now().minusDays(15))
                .groupBy("name")
                .orderByAsc("name");

        return this.listMaps(wrapper).stream()
                .map(m -> new HotelDashboardVO.ChartData(m.get("name").toString(), m.get("value")))
                .collect(Collectors.toList());
    }

    @Override
    public List<HotelDashboardVO.ChartData> getRoomTypeDistribution(Long hotelId) {
        // 1. 获取该酒店的所有订单 (这里假设 Order 实体中有 getOrderNo)
        List<Order> orders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getHotelId, hotelId)
        );

        if (orders.isEmpty()) return new ArrayList<>();

        // 2. 提取 ID 集合

        List<Long> orderIds = orders.stream().map(Order::getId).collect(Collectors.toList());

        // 3. 聚合查询
        QueryWrapper<OrderItem> wrapper = new QueryWrapper<>();
        wrapper.select("room_type_name as name", "count(*) as value")
                .in("order_id", orderIds)
                .groupBy("room_type_name");

        List<Map<String, Object>> list = orderItemMapper.selectMaps(wrapper);

        return list.stream()
                .map(m -> new HotelDashboardVO.ChartData(
                        String.valueOf(m.get("name")),
                        m.get("value")
                ))
                .collect(Collectors.toList());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result cancelOrder(String orderNo) {
        log.info("接收到取消订单请求：{}", orderNo);
        Order order = this.getOne(new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo));

        if (order == null) return Result.error(400, "订单不存在");

        // 1. 状态校验：只有待支付(1)或已支付(2)可以取消
        if (order.getStatus() != 1 && order.getStatus() != 2) {
            return Result.error(400, "当前订单状态不可取消");
        }

        Integer oldStatus = order.getStatus();
        // 2. 更新本地订单状态（不论原状态是 1 还是 2，都得先改状态）
        order.setStatus(3); // 3-已取消
        order.setCancelTime(LocalDateTime.now());
        boolean success = this.updateById(order);

        if (!success) {
            throw new RuntimeException("数据库更新失败"); // 触发回滚
        }

        // 3. 获取orderItem传给room，来释放库存
        LambdaQueryWrapper<OrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderItem::getOrderId, order.getId());
        OrderItem item = orderItemMapper.selectOne(wrapper);

        Map<String, Object> msg = new HashMap<>();
        msg.put("status", oldStatus);
        msg.put("orderNo", order.getOrderNo());
        msg.put("userId", order.getUserId());
        msg.put("refundPoints", order.getActualAmount());
        msg.put("cancelTime", order.getCancelTime());
        msg.put("roomTypeId", item.getRoomTypeId());
        msg.put("quantity", item.getQuantity());
        msg.put("checkInDate", item.getCheckInDate());
        msg.put("checkOutDate", item.getCheckOutDate());

        try {
            rabbitTemplate.convertAndSend("order.cancel.exchange", "order.cancel.key", msg);
            log.info("订单 {} 已支付，已发送退款/取消消息到 MQ", orderNo);
        } catch (Exception e) {
            log.error("MQ 消息发送失败，订单号: {}", orderNo, e);
            // 注意：这里可以选择抛出异常回滚数据库，或者记录日志手动补发
            throw new RuntimeException("系统繁忙，取消失败(MQ Error)");
        }

        return Result.success();
    }

    @Override
    public OrderSummaryDTO getHotelOrderSummary(Long hotelId) {
        // 1. 获取今日简报数据
        OrderSummaryDTO summary = orderMapper.getTodayOrderSummary(hotelId);
        System.out.println(summary);
        // 2. 获取7天趋势数据并设置进 DTO
        List<DailyRevenueDTO> trend = orderMapper.getLastSevenDaysRevenue(hotelId);

        System.out.println(trend);
        summary.setLastSevenDaysRevenue(trend);

        return summary;
    }

    @Override
    public IPage<OrderVO> getHotelOrderPage(Map<String, Object> params, Long hotelId) {
        // 构建查询条件
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getHotelId, hotelId)
                .orderByDesc(Order::getCreateTime);

        // 订单号筛选
        if (params.containsKey("orderNo") && StringUtils.hasText((String) params.get("orderNo"))) {
            wrapper.eq(Order::getOrderNo, params.get("orderNo"));
        }

        // 住客姓名筛选（模糊查询）
        if (params.containsKey("contactName") && StringUtils.hasText((String) params.get("contactName"))) {
            wrapper.like(Order::getContactName, params.get("contactName"));
        }

        // 住客手机号筛选
        if (params.containsKey("contactPhone") && StringUtils.hasText((String) params.get("contactPhone"))) {
            wrapper.eq(Order::getContactPhone, params.get("contactPhone"));
        }

        // 状态筛选（支持多个状态）
        if (params.containsKey("status") && StringUtils.hasText((String) params.get("status"))) {
            String statusStr = (String) params.get("status");
            if (statusStr.contains(",")) {
                // 多个状态，用in查询
                List<Integer> statusList = Arrays.stream(statusStr.split(","))
                        .map(Integer::parseInt)
                        .collect(Collectors.toList());
                wrapper.in(Order::getStatus, statusList);
            } else {
                // 单个状态
                wrapper.eq(Order::getStatus, Integer.parseInt(statusStr));
            }
        }

        // 入住日期范围筛选 - checkInDateStart 和 checkInDateEnd
        if (params.containsKey("checkInDateStart") && StringUtils.hasText((String) params.get("checkInDateStart"))) {
            wrapper.ge(Order::getCheckInDate, params.get("checkInDateStart"));
        }
        if (params.containsKey("checkInDateEnd") && StringUtils.hasText((String) params.get("checkInDateEnd"))) {
            wrapper.le(Order::getCheckInDate, params.get("checkInDateEnd"));
        }

        // 金额范围筛选 - minAmount 和 maxAmount
        if (params.containsKey("minAmount") && params.get("minAmount") != null) {
            try {
                Double minAmount = Double.parseDouble(params.get("minAmount").toString());
                wrapper.ge(Order::getActualAmount, minAmount);
            } catch (NumberFormatException e) {
                // 如果转换失败，忽略此条件
                log.warn("minAmount参数格式错误: {}", params.get("minAmount"));
            }
        }
        if (params.containsKey("maxAmount") && params.get("maxAmount") != null) {
            try {
                Double maxAmount = Double.parseDouble(params.get("maxAmount").toString());
                wrapper.le(Order::getActualAmount, maxAmount);
            } catch (NumberFormatException e) {
                // 如果转换失败，忽略此条件
                log.warn("maxAmount参数格式错误: {}", params.get("maxAmount"));
            }
        }

        // 支付方式筛选
        if (params.containsKey("paymentMethod") && StringUtils.hasText((String) params.get("paymentMethod"))) {
            String paymentMethodStr = (String) params.get("paymentMethod");
            if (paymentMethodStr.contains(",")) {
                // 多个支付方式
                List<Integer> methodList = Arrays.stream(paymentMethodStr.split(","))
                        .map(Integer::parseInt)
                        .collect(Collectors.toList());
                wrapper.in(Order::getPaymentMethod, methodList);
            } else {
                // 单个支付方式
                wrapper.eq(Order::getPaymentMethod, Integer.parseInt(paymentMethodStr));
            }
        }

        // 执行分页查询
        Long pageNum = Long.parseLong(params.get("pageNum").toString());
        Long pageSize = Long.parseLong(params.get("pageSize").toString());
        IPage<Order> orderPage = orderMapper.selectPage(
                new Page<>(pageNum, pageSize),
                wrapper
        );

        // 转换为VO
        return orderPage.convert(order -> {
            OrderVO vo = new OrderVO();
            BeanUtils.copyProperties(order, vo);

            // 判断是否已评价（需要根据你的业务逻辑实现）
            // 这里需要根据你的评价表结构来实现
//            boolean hasReview = checkOrderHasReview(order.getId());
            vo.setHasReview(false);

            return vo;
        });
    }


    @Override
    public boolean updateOrderStatus(Long orderId, Integer status, Long hotelId) {
        // 1. 先校验订单是否属于本酒店
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getHotelId().equals(hotelId)) {
            return false;
        }
        // 2. 更新时间戳 & 状态
        order.setStatus(status);
        // 特殊状态补充时间字段
        if (status == 3) order.setCancelTime(LocalDateTime.now());
        if (status == 4) order.setCompleteTime(LocalDateTime.now());
        if (status == 5) order.setCompleteTime(LocalDateTime.now());
        return updateById(order);
    }

}
