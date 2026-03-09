package com.demo.modules.reviewservice.domain.dto;


import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.List;

@Data
public class ReviewDTO {
    @NotNull(message = "订单NO不能为空")
    private Long orderId;

    @NotNull(message = "酒店ID不能为空")
    private Long hotelId;

    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分最小为1分")
    @Max(value = 5, message = "评分最大为5分")
    private Integer score;

    @NotBlank(message = "评价内容不能为空")
    @Size(min = 10, max = 500, message = "评价内容长度应在10-500字之间")
    private String content;

    // 图片URL列表
    private List<String> imageUrls;

    // 标签列表
    private List<String> tags;
}
