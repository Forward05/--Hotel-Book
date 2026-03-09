package com.demo.modules.orderservice.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("refund_record")
public class RefundRecord {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private String orderNo;
    private Double refundAmount;
    private String refundReason;
    private Integer refundStatus;
    private String transactionNo;
    private LocalDateTime refundTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
