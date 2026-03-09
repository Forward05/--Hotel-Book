package com.demo.modules.hotelservice.domain.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class HotelApplyDTO {

    @NotBlank(message = "酒店名称不能为空")
    @Size(max = 100, message = "酒店名称不能超过100个字符")
    private String hotelName;

    @NotNull(message = "酒店类型不能为空")
    private Integer hotelType;

    @NotNull(message = "星级不能为空")
    @Min(value = 1, message = "星级至少为1星")
    @Max(value = 5, message = "星级最多为5星")
    private Integer starLevel;

    @NotBlank(message = "酒店地址不能为空")
    @Size(max = 200, message = "地址不能超过200个字符")
    private String address;

    @NotNull(message = "客房数量不能为空")
    @Min(value = 1, message = "客房数量至少为1间")
    private Integer roomCount;

    @NotBlank(message = "联系人姓名不能为空")
    @Size(max = 50, message = "联系人姓名不能超过50个字符")
    private String contactName;

    @NotBlank(message = "联系电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入有效的手机号")
    private String contactPhone;

    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱不能超过100个字符")
    private String email;

    private String licenseUrl;

    @Size(max = 500, message = "备注不能超过500个字符")
    private String remark;
}