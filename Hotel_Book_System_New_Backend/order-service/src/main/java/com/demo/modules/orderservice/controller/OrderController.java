package com.demo.modules.orderservice.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.demo.modules.commonapi.dto.OrderItemDTO;
import com.demo.modules.commonapi.dto.OrderSummaryDTO;
import com.demo.modules.commoncore.domain.Result;
import com.demo.modules.commoncore.utils.PageUtils;
import com.demo.modules.commoncore.utils.UserContext;
import com.demo.modules.orderservice.domain.dto.OrderRequestDTO;
import com.demo.modules.orderservice.domain.entity.Order;
import com.demo.modules.orderservice.domain.entity.OrderItem;
import com.demo.modules.orderservice.domain.vo.OrderVO;
import com.demo.modules.orderservice.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@CrossOrigin
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    private final RabbitTemplate rabbitTemplate;

    /**
     * 创建订单,返回订单号
     *
     * @param requestDTO
     * @return
     */
    @PostMapping("/create")
    public Result createOrder(@RequestBody OrderRequestDTO requestDTO) {
        log.info("createOrder: {}", requestDTO);
        String orderNo = orderService.createOrder(requestDTO);
        return Result.success(orderNo);
    }


    @GetMapping("/list/{userId}")
    public Result getOrderList(
            @PathVariable Long userId,
            @RequestParam Map<String, Object> params) {

        long pageNum = PageUtils.getPageNum(params);
        long pageSize = PageUtils.getPageSize(params);

        // 必须要从 params 里拿 status！
        Integer status = null;
        if (params.get("status") != null) {
            String s = params.get("status").toString();
            // 前端传 0 代表全部，后端 SQL 就不需要加 status 条件
            if (!"0".equals(s) && !"".equals(s)) {
                status = Integer.parseInt(s);
            }
        }

        // 传给 service 时带上 status
        IPage<OrderVO> pageResult = orderService.getUserOrderPage(pageNum, pageSize, userId, status);
        return Result.success(new PageUtils(pageResult));
    }


    @GetMapping("/pay-detail/{orderNo}")
    public Result getPayDetail(@PathVariable String orderNo) {
        OrderVO vo = orderService.getOrderByNo(orderNo);
        if (vo == null) return Result.error(400, "订单不存在");

        // 1. 设置失效时间限制
        long expireLimit = 10 * 60;

        // 2. 将 LocalDateTime 转换为秒 (需要指定时区偏移，通常用系统默认或 +8)
        long createTimeSecond = vo.getCreateTime().toEpochSecond(ZoneOffset.of("+8"));

        // 3. 获取当前时间的秒数
        long nowSecond = LocalDateTime.now().toEpochSecond(ZoneOffset.of("+8"));

        // 4. 计算剩余秒数
        long remainSeconds = expireLimit - (nowSecond - createTimeSecond);

        Map<String, Object> data = new HashMap<>();
        data.put("orderNo", vo.getOrderNo());
        data.put("amount", vo.getTotalAmount());
        data.put("remainSeconds", Math.max(0, remainSeconds)); // 确保不返回负数

        return Result.success(data);
    }


    @GetMapping("/detail/{orderNo}")
    public Result getOrderDetail(@PathVariable String orderNo) {
        OrderVO vo = orderService.getOrderByNo(orderNo);
        if (vo == null) return Result.error(400, "订单不存在");
        return Result.success(vo);
    }



    @PostMapping("/cancel/{orderNo}")
    @Transactional(rollbackFor = Exception.class)
    public Result cancelOrder(@PathVariable String orderNo) {
        return orderService.cancelOrder(orderNo);
    }


    @PostMapping("/OrderItem/batch/items")
    Map<Long, OrderItemDTO> getItemsForReviews(@RequestBody List<Long> orderIds) {
        return orderService.getItemForReview(orderIds);
    }


    @GetMapping("/internal/order-summary")
    public Result getOrderSummary(@RequestParam Long hotelId) {
        OrderSummaryDTO hotelOrderSummary = orderService.getHotelOrderSummary(hotelId);
        System.out.println(">>>>>> 返回结果: " + hotelOrderSummary);
        return  Result.success(hotelOrderSummary);
    }


    /**
     * 供给酒店管理员查询酒店订单
     */
    @GetMapping("/hotel-order-list")
    public Result getHotelOrderList(@RequestParam Map<String, Object> params) {
        Long hotelId = UserContext.getHotelId();
        IPage<OrderVO> pageResult = orderService.getHotelOrderPage(params, hotelId);
        return Result.success(new PageUtils(pageResult));
    }

    /**
     * 酒店管理员修改订单状态
     */
    @PatchMapping("/hotel-order-status/{id}")
    public Result updateOrderStatus(@PathVariable Long id,
                                    @RequestParam Integer status) {
        // 只允许当前酒店管理员改自己酒店的订单
        Long hotelId = UserContext.getHotelId();
        boolean ok = orderService.updateOrderStatus(id, status, hotelId);
        return ok ? Result.success() : Result.error(400,"更新失败或订单不属于本酒店");
    }
}
