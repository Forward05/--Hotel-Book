package com.demo.modules.reviewservice.domain.vo;

import com.demo.modules.reviewservice.domain.dto.ManagerReplyDTO;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ManagerReplyVO {
    private Long id;
    private String orderNo; // 对应 order 表的 order_no
    private Long hotelId;
    private Long userId;
    private String userName; // 对应 user 表的 username
    private String userAvatar; // 对应 user 表的 avatar
    private String userPhone; // 对应 user 表的 phone
    private Integer score;
    private String content;
    private LocalDateTime createTime;
    private String roomName; // 对应 order_item 表的 room_type_name
    private LocalDate checkInDate; // 对应 order 表的 check_in_date
    private Double orderAmount; // 对应 order 表的 actual_amount
    private List<ManagerReplyDTO> replies; // 对应的回复列表
}
