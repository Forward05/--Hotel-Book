package com.demo.modules.commonapi.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RoomTypeVO {
    /**
     * 房型ID
     */
    private Long id;

    /**
     * 酒店ID
     */
    private Long hotelId;

    /**
     * 房型名称
     */
    private String name;

    /**
     * 房型描述
     */
    private String description;

    /**
     * 房间面积
     */
    private Double roomArea;

    /**
     * 床型
     */
    private String bedType;


    /**
     * 容纳人数
     */
    private Integer maxGuestCount;

    /**
     *基础价格
     */
    private double price;

    /**
     * 房型状态：0-下架，1-上架
     */
    private Integer status;

    /**
     * 总数量
     */
    private Integer totalQuantity;

    /**
     * 可用库存
     */
    private Integer availableStock;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

}
