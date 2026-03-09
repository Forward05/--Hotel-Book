package com.demo.modules.commonapi.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class OrderItemDTO {
    private Long orderId;

    private String roomTypeName;

    private Integer quantity;

    private Double price;

    private LocalDate checkInDate;

    private LocalDate checkOutDate;
}
