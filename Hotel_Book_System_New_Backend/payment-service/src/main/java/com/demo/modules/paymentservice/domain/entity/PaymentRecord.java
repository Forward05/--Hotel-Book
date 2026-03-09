package com.demo.modules.paymentservice.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("payment_record")
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class PaymentRecord implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    @TableId(value = "id", type = IdType.AUTO)
    private String id;
    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 用户id
     */
    private Long userId;
    /**
     * 支付金额
     */
    private double paymentAmount;

    /**
     * 支付方式
     */
    private Integer paymentMethod;

    /**
     * 支付状态
     */
    private Integer paymentStatus;

    /**
     * 支付流水号
     */
    private String transactionNo;

    /**
     * 第三方交易号
     */
    private LocalDateTime paymentTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
