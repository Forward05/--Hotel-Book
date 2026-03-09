package com.demo.modules.roomservice.domain.entity;

import lombok.Data;

import java.time.LocalDate;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 房间库存实体类
 */
@Data
@Accessors(chain = true)
@TableName("room_inventory")
public class RoomInventory implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 房型ID
     */
    private Long roomTypeId;

    /**
     * 日期
     */
    private LocalDate checkDate;

    /**
     * 可用数量 (当前真正能卖的数量)
     */
    private Integer availableQuantity;

    /**
     * 已售数量 (已下单且已支付的库存)
     */
    private Integer soldQuantity;

    /**
     * 总数量 (房型定义的总物理房间数)
     */
    private Integer totalQuantity;

    /**
     * 锁定数量 (已下单但未支付的库存)
     */
    private Integer lockedQuantity;
}