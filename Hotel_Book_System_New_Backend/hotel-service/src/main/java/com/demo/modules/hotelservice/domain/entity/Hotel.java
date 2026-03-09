package com.demo.modules.hotelservice.domain.entity;


import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 酒店实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("hotel")
public class Hotel implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 酒店ID
     */
    @TableId
    private Long id;

    /**
     * 酒店名称
     */
    private String name;

    /**
     * 酒店描述
     */
    private String description;

    /**
     * 酒店星级：1-5星
     */
    private Integer starLevel;

    /**
     * 酒店评分
     */
    private Double score;

    /**
     * 商圈ID
     */
    private Long businessDistrictId;

    /**
     * 商圈名称
     */
    private String businessDistrictName;

    /**
     * 地址ID
     */
    private Long addressId;

    /**
     * 经度
     */
    private Double longitude;

    /**
     * 纬度
     */
    private Double latitude;

    /**
     * 酒店状态：0-下架，1-上架
     */
    private Integer status;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 开业时间
     */
    private LocalDateTime openingTime;

    /**
     * 装修时间
     */
    private LocalDateTime renovationTime;

    /**
     * 最低价
     */
    private Double lowestPrice;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;


}

