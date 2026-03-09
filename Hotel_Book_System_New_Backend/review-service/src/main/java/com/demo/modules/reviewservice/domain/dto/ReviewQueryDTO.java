package com.demo.modules.reviewservice.domain.dto;
import lombok.Data;


@Data
public class ReviewQueryDTO  {
    private Long hotelId;
    private Long userId;
    private Integer minScore;
    private Integer maxScore;
    private Integer status;      // 审核状态
    private String keyword;      // 搜索关键词
    private Integer sortBy;      // 1-最新，2-评分高到低，3-评分低到高
    private Boolean hasImage;    // 是否只看有图评价
    private Boolean isOwner;     // 只看酒店主人回复
}