package com.demo.modules.hotelservice.domain.esDoc;

import lombok.Data;
import org.springframework.data.annotation.Id;

import java.util.List;

@Data
public class HotelDoc {
    @Id
    private Long id;

    private String name;

    private String city;

    private Double score;

    private Integer starLevel;

    private Double lowestPrice;

    private String description;

    private String businessDistrictName;

    private Integer status;

    private String phone;

    private String location;  // 格式："纬度,经度"

    private List<String> tags;

    private Long businessDistrictId;

    private Long addressId;

    private String addressName;
}