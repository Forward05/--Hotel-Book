package com.demo.modules.hotelservice.domain.dto;

import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
@Data
public class HotelUpdateDTO{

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
     * 商圈名称
     */
    private String businessDistrictName;


    /**
     * 酒店状态：0-下架，1-上架
     */
    private Integer status;

    /**
     * 联系电话
     */
    private String phone;


    /**
     * 装修时间
     */
    private LocalDateTime renovationTime;

}
