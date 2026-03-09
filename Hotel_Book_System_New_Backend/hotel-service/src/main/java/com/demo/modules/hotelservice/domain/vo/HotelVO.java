package com.demo.modules.hotelservice.domain.vo;

import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class HotelVO {
    /**
     * 酒店ID
     */
    @TableId
    private String id;

    /**
     * 酒店名称
     */
    private String name;


    /**
     * 酒店星级：1-5星
     */
    private Integer starLevel;

    /**
     * 酒店评分
     */
    private Double score;


    /**
     * 商圈名称
     */
    private String businessDistrictName;

    /**
     * 地址ID
     */
    private Long addressId;

    /**
     * 地址名称
     */
    private String addressName;

    /**
     * 酒店描述
     */
    private String description;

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
     * 最低价
     */
    private Double lowestPrice;

    /**
     * 开业时间
     */
    private LocalDateTime openingTime;

    /**
     * 装修时间
     */
    private LocalDateTime renovationTime;

    /**
     * 距离（搜索时计算）
     */
    private Double distance;

    /**
     * 位置文本
     */
    private String locationText;
}
