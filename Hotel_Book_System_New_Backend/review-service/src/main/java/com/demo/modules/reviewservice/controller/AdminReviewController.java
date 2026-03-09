package com.demo.modules.reviewservice.controller;

import com.demo.modules.commoncore.domain.Result;
import com.demo.modules.commoncore.utils.UserContext;
import com.demo.modules.reviewservice.domain.dto.AdminReviewAuditDTO;
import com.demo.modules.reviewservice.domain.vo.AdminReviewVO;
import com.demo.modules.reviewservice.domain.vo.ManagerReplyVO;
import com.demo.modules.reviewservice.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/review/admin")
public class AdminReviewController {

    @Autowired
    private ReviewService reviewService;

    /**
     * 超级管理员审核评价
     * 只有拥有 ADMIN 角色或者 operate:review:audit 权限的人才能访问
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/audit")
    public Result auditReview(@RequestBody AdminReviewAuditDTO auditDTO) {
        boolean success = reviewService.updateReviewStatus(auditDTO.getReviewId(), auditDTO.getStatus());
        return success ? Result.success("操作成功") : Result.error(400, "操作失败，评价不存在");
    }

    /**
     * 获取管理员界面的评价列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasRole('ADMIN')")
    public Result getHotelReviewList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        // 将参数传递给 Service
        List<AdminReviewVO> list = reviewService.getAdminReviewList(keyword, status);
        return Result.success(list);
    }

}
