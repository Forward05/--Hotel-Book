package com.demo.modules.reviewservice.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.demo.modules.commoncore.domain.Result;
import com.demo.modules.commoncore.utils.PageUtils;
import com.demo.modules.commoncore.utils.UserContext;
import com.demo.modules.reviewservice.domain.dto.ReviewDTO;
import com.demo.modules.reviewservice.domain.dto.ReviewReplyDTO;
import com.demo.modules.reviewservice.domain.entity.Review;
import com.demo.modules.reviewservice.service.ReviewService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/review/user")
public class UserReviewController {

    @Autowired
    private ReviewService reviewService;

    /**
     * 获取已评论的订单
     */
    @GetMapping("/get-reviewed-ids")
    public Result getReviewedIds(@RequestParam("orderIds") List<Long> orderIds) {
        List<Review> list = reviewService.list(new LambdaQueryWrapper<Review>()
                .in(Review::getOrderId, orderIds)
                .select(Review::getOrderId));

        Set<Long> reviewedIds = list.stream()
                .map(Review::getOrderId)
                .collect(Collectors.toSet());
        return Result.success(reviewedIds);
    }

    /**
     * 发表评价
     */
    @PostMapping("/submit")
    public Result submit(@RequestBody ReviewDTO reviewDTO) {
        Long userId = UserContext.getUserId();
        log.info("userId: {}", userId);
        reviewService.submitReview(reviewDTO, userId);
        return Result.success();
    }

    /**
     * 分页查询评价列表
     */
    @GetMapping("/page")
    public Result getHotelReviews(@RequestParam Map<String, Object> params) {
        PageUtils page=reviewService.getReviewPageByUserId(params);
        return Result.success().put("pages",page);
    }

    /**
     * 用户追评
     */
    @PostMapping("/reply")
    public Result userReply(@RequestBody ReviewReplyDTO replyDTO) {
        Long userId = UserContext.getUserId();
        reviewService.addUserReply(replyDTO, userId);
        return Result.success();
    }


    /**
     * 普通用户在酒店详情页看到该酒店通过审核的评价列表
     */
    @GetMapping("/{hotelId}")
    public Result getHotelReviews(@PathVariable Long hotelId , @RequestParam Map<String, Object>params) {
        System.out.println("收到评价查询请求，hotelId: " + hotelId + ", params: " + params);
        IPage page = reviewService.getReviewPageByHotelId(hotelId, params);
        return Result.success().put("page", new PageUtils(page));
    }
}