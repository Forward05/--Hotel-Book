package com.demo.modules.reviewservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.demo.modules.reviewservice.domain.entity.ReviewReply;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

//@Mapper
public interface ReviewReplyMapper extends BaseMapper<ReviewReply> {
    @Insert("INSERT INTO review_reply (review_id, reply_content, reply_type, reply_user_id, create_time) " +
            "VALUES (#{reviewId}, #{replyContent}, #{replyType}, #{replyUserId}, #{createTime})")
    int insert(ReviewReply entity);
}
