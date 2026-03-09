package com.demo.modules.orderservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.demo.modules.orderservice.domain.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {
}
