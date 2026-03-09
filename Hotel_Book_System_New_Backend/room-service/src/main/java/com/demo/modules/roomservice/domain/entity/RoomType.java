package com.demo.modules.roomservice.domain.entity;


import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 房型实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("room_type")
public class RoomType implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 房型ID
     */
    @TableId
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
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;



}
