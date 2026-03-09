package com.demo.modules.hotelservice.domain.dto;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * 酒店搜索条件VO
 */
@Data
public class SearchDTO {
    /**
     * 城市名称
     */
    private String city;

    /**
     * 商圈ID
     */
    private Long businessDistrictId;

    /**
     * 关键词
     */
    private String keyword;

    /**
     * 最低价格
     */
    private Double minPrice;

    /**
     * 最高价格
     */
    private Double maxPrice;

    /**
     * 最低评分
     */
    private Double minScore;

    /**
     * 酒店星级：1-5星
     */
    private Integer starLevel;

    /**
     * 排序方式：1-价格升序，2-价格降序，3-评分升序，4-评分降序
     */
    private Integer sortBy;

    /**
     * 页码
     */
    private Integer page;

    /**
     * 每页数量
     */
    private Integer size;

    /**
     * 经度
     *
     */
    private Double longitude;

    /**
     * 纬度
     */
    private Double latitude;

    /**
     * 地址名称
     */
    private String addressName;

    /**
     * 酒店状态：0-下架，1-上架
     */
    private Integer status;

    /**
     * 是否升序
     */
    private Boolean asc = true;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDate checkIn;


    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDate checkOut;
}

