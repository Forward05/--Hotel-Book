package com.demo.modules.reviewservice.mapper;

import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.demo.modules.commonapi.dto.ReviewStatsDTO;
import com.demo.modules.reviewservice.domain.entity.Review;
import com.demo.modules.reviewservice.domain.vo.AdminReviewVO;
import com.demo.modules.reviewservice.domain.vo.ManagerReplyVO;
import com.demo.modules.reviewservice.domain.vo.ReviewVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

//@Mapper
public interface ReviewMapper extends BaseMapper<Review> {
    /**
     * 分页查询评价列表，包含关联的回复
     *
     * @param page    分页参数
     * @param hotelId 租户隔离：酒店ID
     * @return 包含回复列表的VO
     */
    IPage<ReviewVO> selectReviewPageWithReplies(IPage<ReviewVO> page, @Param("hotelId") Long hotelId);


    /**
     * 查询管理端评价列表
     */
    @InterceptorIgnore(tenantLine = "true")
    List<ManagerReplyVO> selectManagerReviewList(@Param("hotelId") Long hotelId,
                                                 @RequestParam(required = false) Integer score,
                                                 @RequestParam(required = false) Integer replyStatus,
                                                 @RequestParam(required = false) String keyword);


    @InterceptorIgnore(tenantLine = "true")
    List<AdminReviewVO> selectAdminReviewList(@Param("keyword") String keyword, @Param("status") Integer status);



    ReviewStatsDTO getReviewStatsByHotelId(Long hotelId);
}
