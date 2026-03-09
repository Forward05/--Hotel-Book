package com.demo.modules.orderservice.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDate;

@Data
@TableName("order_item")
public class OrderItem implements Serializable {

    @TableId(value = "id", type = IdType.AUTO) // 数据库自增
    private Long id;

    private Long orderId;

    private Long roomTypeId;

    private String roomTypeName;

    private Integer quantity;

    private Double price;

    private Double subtotalAmount;

    private LocalDate checkInDate;

    private LocalDate checkOutDate;
}
