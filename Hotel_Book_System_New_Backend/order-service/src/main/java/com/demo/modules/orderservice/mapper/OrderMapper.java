package com.demo.modules.orderservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.demo.modules.commonapi.dto.DailyRevenueDTO;
import com.demo.modules.commonapi.dto.OrderSummaryDTO;
import com.demo.modules.orderservice.domain.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    @Update("UPDATE orders SET status = 4, complete_time = NOW(), update_time = NOW() " +
            "WHERE status = 2 AND check_out_date <= #{today}")
    int completePastOrders(@Param("today") LocalDate today);

    Double getSumRevenue(Long hotelId, LocalDate now);

    OrderSummaryDTO getTodayOrderSummary(Long hotelId);

    List<DailyRevenueDTO> getLastSevenDaysRevenue(Long hotelId);
}
