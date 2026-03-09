package com.demo.modules.reviewservice.service.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.demo.modules.common.Exception.BusinessException;
import com.demo.modules.commonapi.client.HotelClient;
import com.demo.modules.commonapi.client.OrderClient;
import com.demo.modules.commonapi.dto.OrderItemDTO;
import com.demo.modules.commonapi.dto.ReviewStatsDTO;
import com.demo.modules.commoncore.utils.PageUtils;
import com.demo.modules.commoncore.utils.UserContext;
import com.demo.modules.reviewservice.domain.dto.ManagerReplyDTO;
import com.demo.modules.reviewservice.domain.dto.ReviewDTO;
import com.demo.modules.reviewservice.domain.dto.ReviewReplyDTO;
import com.demo.modules.reviewservice.domain.entity.Review;
import com.demo.modules.reviewservice.domain.entity.ReviewReply;
import com.demo.modules.reviewservice.domain.vo.AdminReviewVO;
import com.demo.modules.reviewservice.domain.vo.ManagerReplyVO;
import com.demo.modules.reviewservice.domain.vo.ReviewItemVO;
import com.demo.modules.reviewservice.domain.vo.ReviewVO;
import com.demo.modules.reviewservice.mapper.ReviewMapper;
import com.demo.modules.reviewservice.mapper.ReviewReplyMapper;
import com.demo.modules.reviewservice.service.ReviewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewServiceImpl extends ServiceImpl<ReviewMapper, Review> implements ReviewService {

    private final ReviewMapper reviewMapper;
    private final ReviewReplyMapper replyMapper;

    private final HotelClient hotelClient;
    private final OrderClient orderClient;

    /**
     * 获取评论列表（包含已有的回复）
     */
    @Override
    public List<ManagerReplyVO> getReviewList(Long hotelId, Integer score, Integer replyStatus, String keyword) {
        return reviewMapper.selectManagerReviewList(hotelId, score, replyStatus, keyword);
    }

    /**
     * 管理员提交回复
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void replyFromManager(ManagerReplyDTO replyDTO) {
        // 1. 构造实体类插入 review_reply 表
        ReviewReply replyEntity = new ReviewReply();
        replyEntity.setReviewId(replyDTO.getReviewId());
        replyEntity.setReplyContent(replyDTO.getReplyContent());
        replyEntity.setReplyType(1); // 1-酒店回复
        replyEntity.setReplyUserId(replyDTO.getReplyUserId());
        replyEntity.setCreateTime(LocalDateTime.now());

        // 执行插入操作
        replyMapper.insert(replyEntity);

        // 2. (非常重要) 更新 review 表的状态
        // 假设状态：0-待处理，1-已回复
        // 这样前端就可以根据状态过滤出“未回复”的评论

        // 3. (进阶) 发送站内信通知用户
        // 插入一条记录到 notification 表
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateReviewStatus(Long reviewId, Integer status) {
        // 使用 LambdaUpdateChainWrapper 一行搞定
        return this.lambdaUpdate()
                .eq(Review::getId, reviewId)
                .set(Review::getStatus, status)
                .set(Review::getUpdateTime, LocalDateTime.now())
                .update();
    }

    @Override
    public List<AdminReviewVO> getAdminReviewList(String keyword, Integer status) {
        // 调用 Mapper 时传入参数
        return baseMapper.selectAdminReviewList(keyword, status);
    }

    @Override
    public ReviewStatsDTO getReviewStats(Long hotelId) {

        ReviewStatsDTO stats = reviewMapper.getReviewStatsByHotelId(hotelId);

        // 如果该酒店暂无评价，返回一个初始化的空统计对象，避免前端报错
        if (stats == null) {
            stats = new ReviewStatsDTO();
            stats.setHotelId(hotelId);
            stats.setReviewCount(0);
            stats.setAvgScore(0.0);
        }

        return stats;
    }

    @Override
    public IPage getReviewPageByHotelId(Long hotelId, Map<String, Object> params) {
        try {
            Integer pageNum = Integer.valueOf(params.getOrDefault("page", "1").toString());
            Integer pageSize = Integer.valueOf(params.getOrDefault("limit", "10").toString());
            Integer score = params.containsKey("score") ? Integer.valueOf(params.get("score").toString()) : null;

            Page<Review> page = new Page<>(pageNum, pageSize);
            LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();

            // 只查询已审核的评价
            wrapper.eq(Review::getHotelId, hotelId);
            wrapper.eq(Review::getStatus, 1);

            // 按评分筛选
            if (score != null && score > 0 && score <= 5) {
                wrapper.eq(Review::getScore, score);
            }

            // 按创建时间倒序
            wrapper.orderByDesc(Review::getCreateTime);

            // 执行查询
            IPage<Review> reviewPage = page(page, wrapper);

            // 转换为VO
            List<ReviewItemVO> reviewItems = reviewPage.getRecords().stream()
                    .map(review -> {
                        ReviewItemVO item = new ReviewItemVO();
                        BeanUtils.copyProperties(review, item);
                        return item;
                    })
                    .collect(Collectors.toList());

            // 创建返回的分页对象
            Page<ReviewItemVO> resultPage = new Page<>();
            resultPage.setRecords(reviewItems);
            resultPage.setTotal(reviewPage.getTotal());
            resultPage.setCurrent(reviewPage.getCurrent());
            resultPage.setSize(reviewPage.getSize());
            resultPage.setPages(reviewPage.getPages());

            return resultPage;

        } catch (Exception e) {
            log.error("获取酒店评价列表失败, params: {}", params, e);
            throw new RuntimeException("获取评价列表失败");
        }
    }


    @Override
    public PageUtils getReviewPageByUserId(Map<String, Object> params) {
        // 1. 获取分页参数 (保持不变)
        long pageNum = PageUtils.getPageNum(params);
        long pageSize = PageUtils.getPageSize(params);
        Long userId = UserContext.getUserId();

        // 2. 分页查询评价主表
        IPage<Review> page = this.page(new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getUserId, userId)
                        .orderByDesc(Review::getCreateTime));

        List<Review> records = page.getRecords();
        if (records.isEmpty()) {
            return new PageUtils(page);
        }
        // 3. 提取酒店名称
        List<Long> hotelIds = records.stream().map(Review::getHotelId).distinct().toList();

        Map<Long, String> hotelNameMap = new HashMap<>();
        try {
            hotelNameMap = hotelClient.getHotelNames(hotelIds);
        } catch (Exception e) {
            log.error("酒店服务调用失败", e);
        }

        // 3. 提取业务 ID (评价 ID 用于查回复，订单 ID 用于查订单详情)
        List<Long> reviewIds = records.stream().map(Review::getId).toList();
        List<Long> orderIds = records.stream().map(Review::getOrderId).distinct().toList();

        // 4. 批量查询回复表 (本地数据库操作)
        List<ReviewReply> replies = replyMapper.selectList(
                new LambdaQueryWrapper<ReviewReply>().in(ReviewReply::getReviewId, reviewIds)
        );
        Map<Long, String> replyMap = replies.stream().collect(Collectors.toMap(
                ReviewReply::getReviewId,
                ReviewReply::getReplyContent,
                (v1, v2) -> v1
        ));

        // 5. 【核心优化】批量查询远程订单项数据 (1次 Feign 代替 N 次)
        Map<Long, OrderItemDTO> orderItemMap = new HashMap<>();
        try {
            orderItemMap = orderClient.getItemsForReviews(orderIds);
        } catch (Exception e) {
            log.error("远程调用订单服务失败", e);
            // 这里可以根据业务决定是抛异常还是返回空订单详情
        }

        // 6. 组装 VO (纯内存操作)
        Map<Long, String> finalHotelNameMap = hotelNameMap;
        Map<Long, OrderItemDTO> finalOrderItemMap = orderItemMap;
        List<ReviewVO> voList = records.stream().map(entity -> {
            ReviewVO vo = new ReviewVO();
            BeanUtils.copyProperties(entity, vo);

            vo.setHotelName(finalHotelNameMap.getOrDefault(entity.getHotelId(), "雅致酒店"));
            vo.setReplyContent(replyMap.get(entity.getId()));
            vo.setOrderItemDTO(finalOrderItemMap.get(entity.getOrderId()));

            return vo;
        }).toList();

        return new PageUtils(page.getTotal(), page.getSize(), page.getCurrent(), voList);
    }

    /**
     * 提交评价
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitReview(ReviewDTO reviewDTO, Long userId) {
        Long count = baseMapper.selectCount(new LambdaQueryWrapper<Review>()
                .eq(Review::getOrderId, reviewDTO.getOrderId()));

        if (count > 0) {
            throw new BusinessException("该订单已评价，请勿重复提交");
        }

        Review review = new Review();
        review.setOrderId(reviewDTO.getOrderId());
        review.setHotelId(reviewDTO.getHotelId());
        review.setUserId(userId);
        review.setScore(reviewDTO.getScore());
        review.setContent(reviewDTO.getContent());
        review.setStatus(0); // 默认待审核
        this.save(review);
    }

    /**
     * 用户发表追评/回复
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addUserReply(ReviewReplyDTO replyDTO, Long userId) {
        // 校验原评价是否存在
        Review review = this.getById(replyDTO.getReviewId());
        if (review == null) {
            throw new RuntimeException("评价不存在");
        }

        ReviewReply reply = new ReviewReply();
        reply.setReviewId(replyDTO.getReviewId());
        reply.setReplyContent(replyDTO.getReplyContent());
        reply.setReplyType(0); // 用户回复
        reply.setReplyUserId(userId);

        replyMapper.insert(reply);
    }

    /**
     * 酒店官方回复
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addHotelReply(Long reviewId, String content, Long userId, Long hotelId) {
        Review review = this.getById(reviewId);
        if (review == null) {
            throw new RuntimeException("评价不存在");
        }

        // 租户隔离校验：确保酒店只能回复自己家的评价
        if (!review.getHotelId().equals(hotelId)) {
            throw new RuntimeException("无权回复其他酒店的评价");
        }

        ReviewReply reply = new ReviewReply();
        reply.setReviewId(reviewId);
        reply.setReplyContent(content);
        reply.setReplyType(1); // 酒店回复
        reply.setReplyUserId(userId);

        replyMapper.insert(reply);
    }

    /**
     * 平台审核评价
     */
    @Override
    public void updateReviewStatus(Long id, Integer status, String reason) {
        Review review = this.getById(id);
        if (review == null) {
            throw new RuntimeException("评价不存在");
        }

        review.setStatus(status);
        // 如果有审核原因字段，可以冗余到评价表或日志表
        this.updateById(review);
    }

    /**
     * 全局搜索评价（管理后台使用）
     */
    @Override
    public Object searchGlobalReviews(Long hotelId, Integer score) {
        // 使用 MyBatis Plus 的 LambdaQueryChainWrapper 进行动态查询
        return this.lambdaQuery()
                .eq(hotelId != null, Review::getHotelId, hotelId)
                .eq(score != null, Review::getScore, score)
                .orderByDesc(Review::getId)
                .list();
    }
}