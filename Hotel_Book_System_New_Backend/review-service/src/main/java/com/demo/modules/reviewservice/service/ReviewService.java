package com.demo.modules.reviewservice.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.demo.modules.commonapi.dto.ReviewStatsDTO;
import com.demo.modules.commoncore.utils.PageUtils;
import com.demo.modules.reviewservice.domain.dto.ManagerReplyDTO;
import com.demo.modules.reviewservice.domain.dto.ReviewDTO;
import com.demo.modules.reviewservice.domain.dto.ReviewReplyDTO;
import com.demo.modules.reviewservice.domain.entity.Review;
import com.demo.modules.reviewservice.domain.vo.AdminReviewVO;
import com.demo.modules.reviewservice.domain.vo.ManagerReplyVO;

import java.util.List;
import java.util.Map;

public interface ReviewService extends IService<Review> {
    PageUtils getReviewPageByUserId(Map<String,Object> params);

    void submitReview(ReviewDTO reviewDTO, Long userId);

    void addUserReply(ReviewReplyDTO replyDTO, Long userId);

    void addHotelReply(Long reviewId, String content, Long userId, Long hotelId);

    void updateReviewStatus(Long id, Integer status, String reason);

    Object searchGlobalReviews(Long hotelId, Integer score);

    void replyFromManager(ManagerReplyDTO replyDTO);

    List<ManagerReplyVO> getReviewList(Long hotelId, Integer score, Integer replyStatus, String keyword);

    boolean updateReviewStatus(Long reviewId, Integer status);

    List<AdminReviewVO> getAdminReviewList(String keyword, Integer status);

    ReviewStatsDTO getReviewStats(Long hotelId);

    IPage getReviewPageByHotelId(Long hotelId,Map<String, Object> params);
}