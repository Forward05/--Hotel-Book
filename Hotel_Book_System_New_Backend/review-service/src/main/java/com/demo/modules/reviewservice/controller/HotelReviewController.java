package com.demo.modules.reviewservice.controller;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.demo.modules.commoncore.utils.PageUtils;
import com.demo.modules.commoncore.domain.Result;

import com.demo.modules.commoncore.utils.UserContext;
import com.demo.modules.reviewservice.domain.dto.ManagerReplyDTO;
import com.demo.modules.reviewservice.domain.vo.ManagerReplyVO;
import com.demo.modules.reviewservice.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/review/hotel")
public class HotelReviewController {

    @Autowired
    private ReviewService reviewService;



    /**
     * 酒店管理员获取评价列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasRole('HOTEL_MANAGER')")
    public Result getHotelReviewList(
            @RequestParam(required = false) Integer score,
            @RequestParam(required = false) Integer replyStatus,
            @RequestParam(required = false) String keyword) {
        Long hotelId = UserContext.getHotelId();
        // 传递筛选参数
        List<ManagerReplyVO> list = reviewService.getReviewList(hotelId, score, replyStatus, keyword);
        return Result.success(list);
    }

    /**
     * 酒店管理员提交回复
     */
    @PostMapping("/reply")
    @PreAuthorize("hasRole('HOTEL_MANAGER')")
    public Result submitReply(@RequestBody ManagerReplyDTO replyDTO) {
        // 1. 数据校验
        if (replyDTO.getReviewId() == null || replyDTO.getReplyContent() == null) {
            return Result.error(400, "评价ID或回复内容不能为空");
        }
        // 2. 执行业务逻辑
        // 内部流程：插入 review_reply (status=0) -> 更新 review (status=1)
        reviewService.replyFromManager(replyDTO);
        return Result.success("回复已提交，请等待超级管理员审核");
    }


    // 获取评价统计
    @GetMapping("/reviews/statistics")
    Result getReviewStats(Long hotelId) {
        return Result.success(reviewService.getReviewStats(hotelId));
    }
}
