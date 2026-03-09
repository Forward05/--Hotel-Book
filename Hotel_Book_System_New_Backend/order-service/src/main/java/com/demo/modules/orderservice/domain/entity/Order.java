package com.demo.modules.orderservice.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("orders")
public class Order implements Serializable {
    @TableId(value = "id")
    private Long id;

    private String orderNo;

    private Long userId;

    private Long hotelId;

    private LocalDate checkInDate;

    private LocalDate checkOutDate;

    private Integer guestCount;

    /**
     * 状态：1-待支付，2-已支付，3-已取消，4-已完成，5-已退款
     */
    private Integer status;

    private Double totalAmount;

    private Double actualAmount;

    /**
     * 1-支付宝，2-微信支付
     */
    private Integer paymentMethod;

    private LocalDateTime paymentTime;

    private LocalDateTime cancelTime;

    private LocalDateTime completeTime;

    private String contactName;

    private String contactPhone;

    private String remark;

    @TableField(insertStrategy = FieldStrategy.NEVER)
    private LocalDateTime createTime;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime updateTime;
}
