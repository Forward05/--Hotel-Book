package com.demo.modules.reviewservice.domain.entity;


import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("review")
public class Review {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;
    private Long hotelId;
    private Long userId;

    private Integer score;      // 1-5分
    private String content;
    private Integer status;     // 0-待审核，1-已审核，2-审核不通过

    private LocalDateTime createTime;

    private LocalDateTime updateTime;


}