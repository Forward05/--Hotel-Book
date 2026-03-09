package com.demo.modules.commonapi.vo;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoomDetailVO {
    private Long id;          // 房型ID
    private String name;      // 房型名称（用于存入 order_item 快照）
    private Double price;     // 房型当前价格（用于计算总金额）
    private Integer stock;    // 剩余库存（可选，用于前端显示）
    private Long hotelId;     // 所属酒店ID
}
