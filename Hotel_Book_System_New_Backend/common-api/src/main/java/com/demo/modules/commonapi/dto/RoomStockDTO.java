package com.demo.modules.commonapi.dto;

import lombok.Data;

@Data
public class RoomStockDTO {
    /**
     * 房型ID
     */
    private Long roomTypeId;

    /**
     * 该日期范围内的最小剩余库存
     */
    private Integer minStock;
}
