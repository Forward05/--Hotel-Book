package com.demo.modules.reviewservice.domain.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class AdminReviewVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;                // 评价ID
    private String content;         // 评价内容
    private Integer score;          // 评分
    private Integer status;         // 0-待审核 1-通过 2-违规
    private LocalDateTime createTime;

    // 用户信息
    private String userName;        // nickname
    private String userAvatar;      // avatar
    private String userPhone;       // phone

    // 酒店与订单信息
    private String hotelName;       // 酒店名
    private Long hotelId;
    private String orderNo;         // 订单号
    private String roomName;        // 房型名
    private Double orderAmount;     // 订单金额
    private String checkInDate;     // 入住日期

    private List<ReviewReplyVO> replies;

    @Data
    public static class ReviewReplyVO {
        private Long id;
        private String replyContent;
        private String replyUserName;
        private LocalDateTime createTime;
    }
}