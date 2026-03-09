package com.demo.modules.hotelservice.domain.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 酒店政策实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("hotel_policy")
public class HotelPolicy implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 政策ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 酒店ID
     */
    private Long hotelId;

    /**
     * 政策类型：1-入住政策，2-退房政策，3-取消政策，4-儿童政策，5-宠物政策，6-其他政策
     */
    private String  policyType;

    /**
     * 政策内容
     */
    private String policyContent;

    /**
     * 政策名称
     */
    private String policyName;
}
