package com.demo.modules.orderservice.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class OrderRequestDTO {
    private Long userId;
    private Long hotelId;
    private Long roomTypeId;
    private Integer quantity;      // 房间数量

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate checkInDate; // 入住日期
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate checkOutDate;
    private String contactName;
    private String contactPhone;
    private String remark;
    private Integer guestCount;
}
