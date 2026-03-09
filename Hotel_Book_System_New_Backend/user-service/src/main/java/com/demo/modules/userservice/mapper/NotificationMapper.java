package com.demo.modules.userservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.demo.modules.userservice.domain.entity.Notification;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface NotificationMapper extends BaseMapper<Notification> {

    // 统计今日发送量
    @Select("<script>" +
            "SELECT COUNT(*) FROM notification WHERE DATE(create_time) = CURDATE() " +
            "<if test='senderId != null'> AND sender_id = #{senderId} </if>" +
            "</script>")
    Long countTodaySent(@Param("senderId") Long senderId);

    // 统计总发送量
    @Select("<script>" +
            "SELECT COUNT(*) FROM notification WHERE 1=1 " +
            "<if test='senderId != null'> AND sender_id = #{senderId} </if>" +
            "</script>")
    Long countTotalSent(@Param("senderId") Long senderId);

    // 获取今日阅读率
    @Select("<script>" +
            "SELECT " +
            "CASE WHEN COUNT(*) = 0 THEN 0 " +
            "ELSE ROUND(SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) * 100.0 / COUNT(*), 2) " +
            "END as read_rate " +
            "FROM notification WHERE DATE(create_time) = CURDATE() " +
            "<if test='senderId != null'> AND sender_id = #{senderId} </if>" +
            "</script>")
    Double getTodayReadRate(@Param("senderId") Long senderId);

    // 按日期统计发送量
    @Select("<script>" +
            "SELECT COUNT(*) FROM notification WHERE DATE(create_time) = #{date} " +
            "<if test='senderId != null'> AND sender_id = #{senderId} </if>" +
            "</script>")
    Long countSentByDate(@Param("date") LocalDate date, @Param("senderId") Long senderId);

    // 获取按角色统计
    @Select("SELECT sender_role, COUNT(*) as count " +
            "FROM notification " +
            "WHERE DATE(create_time) = CURDATE() " +
            "GROUP BY sender_role")
    List<Map<String, Object>> getStatsByRole();

    // 获取酒店统计
    @Select("SELECT n.sender_role, COUNT(*) as count " +
            "FROM notification n " +
            "INNER JOIN user u ON n.user_id = u.id " +
            "WHERE u.hotel_id = #{hotelId} AND DATE(n.create_time) = CURDATE() " +
            "GROUP BY n.sender_role")
    List<Map<String, Object>> getHotelStats(@Param("hotelId") Long hotelId);
}
