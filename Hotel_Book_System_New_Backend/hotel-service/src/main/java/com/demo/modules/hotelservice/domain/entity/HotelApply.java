package com.demo.modules.hotelservice.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("hotel_apply")
public class HotelApply {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String hotelName;

    @TableField("hotel_type")
    private Integer hotelType;

    private Integer starLevel;

    private String address;

    private Integer roomCount;

    private String contactName;

    private String contactPhone;

    private String email;

    private String licenseUrl;

    private String remark;

    private Integer status;

    private String adminRemark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    // 枚举类定义
    public enum HotelType {
        CHAIN(0, "连锁酒店"),
        BOUTIQUE(1, "精品酒店"),
        RESORT(2, "度假酒店"),
        BUSINESS(3, "商务酒店");

        private final Integer code;
        private final String desc;

        HotelType(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }

        public Integer getCode() { return code; }
        public String getDesc() { return desc; }
    }

    public enum Status {
        PENDING(0, "待审核"),
        APPROVED(1, "已通过"),
        REJECTED(2, "已拒绝");

        private final Integer code;
        private final String desc;

        Status(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }

        public Integer getCode() { return code; }
        public String getDesc() { return desc; }
    }
}