package com.demo.modules.userservice.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("point_history")
public class PointHistory {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String orderNo;
    private Double points;
    /** 1-增加, 2-扣减 */
    private Integer type;
    private String description;
    private LocalDateTime createTime;
}
