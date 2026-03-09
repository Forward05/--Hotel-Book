package com.demo.modules.paymentservice.domain.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serial;
import java.time.LocalDateTime;

@Data
public class PayMentDTO {
    /**
     *
     */
    private Long userId;
    /**
     * 订单号
     */
    private String orderNo;
    /**
     * 支付金额
     */
    private double paymentAmount;
    /**
     * 支付方式
     */
    private Integer paymentMethod;
}
