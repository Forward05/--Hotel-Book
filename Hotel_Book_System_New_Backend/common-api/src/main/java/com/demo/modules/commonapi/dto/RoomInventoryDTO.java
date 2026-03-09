package com.demo.modules.commonapi.dto;

import lombok.Data;

@Data
public class RoomInventoryDTO {
    private Long roomTypeId;      // 房型ID
    private String roomTypeName;  // 房型名称
    private Integer totalQuantity; // 总房间数
    private Integer availableQuantity; // 当前可用数
    private Integer lockedQuantity;    // 锁定数(下单未付)
    private Double occupancyRate;      // 入住率 (计算得出：(总-可用)/总)
    private Double currentPrice;       // 今日实际价格
}