package com.demo.modules.roomservice.domain.dto;

import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class RoomTypeDTO{
    /**
     * 房型ID
     */
    private Long id;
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
     * 床型：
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

}
