package com.demo.modules.hotelservice.domain.vo;

import com.demo.modules.commonapi.vo.RoomTypeVO;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 酒店信息返回VO
 */
@Data
public class HotelDetailsVO {
    /**
     * 酒店ID
     */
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
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 地址信息
     */
    private AddressVO address;


    /**
     * 最低价
     */
    private Double lowestPrice;

    /**
     * 图片列表
     */
    private List<ImageVO> images;

    /**
     * 标签列表
     */
    private List<TagVO> tags;

    /**
     * 设施列表
     */
    private List<FacilityVO> facilities;

    /**
     * 政策列表
     */
    private List<PolicyVO> policies;


    /**
     * 房间类型列表
     */
    private List<RoomTypeVO> roomTypes;

    /**
     * 地址VO
     */
    @Data
    public static class AddressVO {
        private String province;
        private String city;
        private String district;
        private String detail;
        private String zipCode;
    }

    /**
     * 图片VO
     */
    @Data
    public static class ImageVO {
        private String imageUrl;
        private Integer imageType;
        private Integer sortOrder;
    }

    /**
     * 标签VO
     */
    @Data
    public static class TagVO {
        private String tagName;
    }

    /**
     * 设施VO
     */
    @Data
    public static class FacilityVO {
        private String facilityName;
        private String facilityDes;
    }

    /**
     * 政策VO
     */
    @Data
    public static class PolicyVO {
        private String policyType;
        private String policyName;
        private String policyContent;
    }
}

