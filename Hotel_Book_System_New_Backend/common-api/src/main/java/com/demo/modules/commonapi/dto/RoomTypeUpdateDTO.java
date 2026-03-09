package com.demo.modules.commonapi.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

// RoomTypeUpdateDTO.java - 房型更新DTO
@Data
public class RoomTypeUpdateDTO {
    @NotNull(message = "房型ID不能为空")
    private Long id;
    
    @NotBlank(message = "房型名称不能为空")
    @Size(max = 50, message = "房型名称不能超过50个字符")
    private String name;
    
    @Size(max = 20, message = "床型不能超过20个字符")
    private String bedType;
    
    @Min(value = 10, message = "面积至少10平方米")
    @Max(value = 500, message = "面积最多500平方米")
    private Integer area;
    
    @DecimalMin(value = "0.00", message = "价格不能小于0")
    private BigDecimal price;
    
    @NotNull(message = "状态不能为空")
    private Integer status;
}