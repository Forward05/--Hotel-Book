package com.demo.modules.reviewservice.domain.vo;

import com.demo.modules.commonapi.dto.OrderItemDTO;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReviewVO {
    private Long id;

    private Long orderId;
    private Long hotelId;
    private String hotelName;
    private Long userId;

    private Integer score;      // 1-5分
    private String content;
    private Integer status;     // 0-待审核，

    private LocalDateTime createTime;

    private String replyContent;

    private OrderItemDTO orderItemDTO;
}
