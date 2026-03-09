package com.demo.modules.reviewservice.domain.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;


@Data
public class ReviewReplyDTO {
    @NotNull(message = "评价ID不能为空")
    private Long reviewId;

    @NotBlank(message = "回复内容不能为空")
    @Size(min = 5, max = 200, message = "回复内容长度应在5-200字之间")
    private String replyContent;

    @NotNull(message = "回复类型不能为空")
    private Integer replyType;  // 0-用户回复，1-酒店回复
}
