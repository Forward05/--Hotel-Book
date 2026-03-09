package com.demo.modules.userservice.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.demo.modules.commonapi.dto.ManagerCreateDTO;
import com.demo.modules.commoncore.utils.PageUtils;
import com.demo.modules.userservice.domain.dto.LoginDTO;
import com.demo.modules.userservice.domain.dto.NotificationSendDTO;
import com.demo.modules.userservice.domain.dto.RegisterDTO;
import com.demo.modules.userservice.domain.entity.User;
import com.demo.modules.commoncore.domain.Result;

import java.util.List;
import java.util.Map;

public interface UserService extends IService<User> {
    /**
     * 用户登录
     */
    Result login(LoginDTO loginDTO);

    /**
     * 用户注册
     */
    Result register(RegisterDTO registerDTO);

    /**
     * 用户注销
     */
    void logout(Long userId, String token);

    /**
     * 添加积分
     */
    boolean addPoints(Long userId, Double amount);

    /**
     * 更新用户积分
     */
    void updatePoints(Long userId, String orderNo, Double points, Integer type);

    /**
     * 初始化酒店管理员账号
     */
    void initHotelManagerAccount(ManagerCreateDTO dto);

    /**
     * 创建通知并发送
     */
    void createAndSendNotification(Long userId, String title, String content);


    /**
     * 分页查询用户通知
     */
    PageUtils queryNotificationPage(Long userId, long pageNum, long pageSize);

    /**
     * 标记通知为已读
     */
    void markNotificationAsRead(Long id);

    /**
     * 标记所有未读消息为已读
     */
    void markAllNotificationsAsRead(Long userId);


    /**
     * 发送通知消息（ADMIN和HOTEL_MANAGER可调用）
     */
    Result sendNotification(NotificationSendDTO dto);

    /**
     * 获取发送方信息和权限
     */
    Result getSenderInfo();

    /**
     * 根据角色搜索用户（ADMIN可搜所有，HOTEL_MANAGER只能搜自己酒店）
     */
    Result searchUsers(String keyword);

    /**
     * 获取发送统计
     */
    Result getSendStats();

    /**
     * 获取酒店管理员列表
     */
    PageUtils queryHotelManagers(Map<String, Object> params);

    boolean updateUserStatus(Long userId, Integer status);

    boolean bindHotelId(Long userId, Long hotelId);

}
