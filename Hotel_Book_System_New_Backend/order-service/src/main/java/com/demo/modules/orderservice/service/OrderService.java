package com.demo.modules.orderservice.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.demo.modules.commonapi.dto.OrderItemDTO;
import com.demo.modules.commonapi.dto.OrderSummaryDTO;
import com.demo.modules.commoncore.domain.Result;
import com.demo.modules.orderservice.domain.dto.OrderRequestDTO;
import com.demo.modules.orderservice.domain.entity.Order;
import com.demo.modules.orderservice.domain.entity.OrderItem;
import com.demo.modules.orderservice.domain.vo.HotelDashboardVO;
import com.demo.modules.orderservice.domain.vo.OrderVO;

import java.util.List;
import java.util.Map;

public interface OrderService extends IService<Order> {
    String createOrder(OrderRequestDTO orderDTO);

    IPage<OrderVO> getUserOrderPage(long pageNum, long pageSize, Long userId, Integer status);

    OrderVO getOrderByNo(String orderNo);

    Map<Long, OrderItemDTO> getItemForReview(List<Long> orderIds );

    HotelDashboardVO.TodaySnapshot getTodaySnapshot(Long hotelId);

    List<HotelDashboardVO.ChartData> getRevenueTrend(Long hotelId);

    List<HotelDashboardVO.ChartData> getRoomTypeDistribution(Long hotelId);

    Result cancelOrder(String orderNo);

    OrderSummaryDTO getHotelOrderSummary(Long hotelId);

    IPage<OrderVO> getHotelOrderPage(Map<String,Object> params, Long hotelId);

    boolean updateOrderStatus(Long id, Integer status, Long hotelId);

}
