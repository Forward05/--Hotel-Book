package com.demo.modules.hotelservice.domain.entity;


import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 酒店图片实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("hotel_image")
public class HotelImage implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 图片ID
     */
    @TableId
    private Long id;

    /**
     * 酒店ID
     */
    private Long hotelId;

    /**
     * 图片URL
     */
    private String imageUrl;

    /**
     * 图片类型：1-封面图，2-详情图
     */
    private Integer imageType;

    /**
     * 排序号
     */
    private Integer sortOrder;


}

