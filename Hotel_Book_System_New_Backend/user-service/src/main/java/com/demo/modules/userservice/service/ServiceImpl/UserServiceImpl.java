package com.demo.modules.userservice.service.ServiceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.demo.modules.commonapi.client.HotelClient;
import com.demo.modules.commonapi.dto.ManagerCreateDTO;
import com.demo.modules.commoncore.config.JwtConfig;
import com.demo.modules.commoncore.domain.Result;
import com.demo.modules.commoncore.utils.JwtUtil;
import com.demo.modules.commoncore.utils.PageUtils;
import com.demo.modules.commoncore.utils.UserContext;
import com.demo.modules.userservice.Handler.MyWebSocketHandler;
import com.demo.modules.userservice.domain.dto.LoginDTO;
import com.demo.modules.userservice.domain.dto.NotificationSendDTO;
import com.demo.modules.userservice.domain.dto.RegisterDTO;
import com.demo.modules.userservice.domain.entity.Notification;
import com.demo.modules.userservice.domain.entity.PointHistory;
import com.demo.modules.userservice.domain.entity.User;
import com.demo.modules.userservice.domain.entity.UserRole;
import com.demo.modules.userservice.domain.enums.RoleConstants;
import com.demo.modules.userservice.domain.vo.UserVO;
import com.demo.modules.userservice.mapper.*;
import com.demo.modules.userservice.service.UserService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    private final StringRedisTemplate redisTemplate;

    private final JwtConfig jwtConfig;

    private final PasswordEncoder passwordEncoder;

    private final JwtUtil jwtUtil;

    private final UserRoleMapper userRoleMapper;

    private final UserMapper userMapper;

    private final PermissionMapper permissionMapper;

    private final ObjectMapper objectMapper;

    private final PointHistoryMapper pointHistoryMapper;

    private final RoleMapper roleMapper;

    private final NotificationMapper notificationMapper;

    private final MyWebSocketHandler myWebSocketHandler;

    private final HotelClient hotelClient;


    @Override
    public Result login(LoginDTO loginDTO) {
        // 1.验证验证码
        if (loginDTO.getCaptcha() == null || loginDTO.getCaptchaKey() == null) {
            return Result.error(400, "验证码不能为空");
        }
        boolean captchaValid = validateCaptcha(loginDTO.getCaptchaKey(), loginDTO.getCaptcha());
        if (!captchaValid) {
            return Result.error(400, "验证码错误或已过期");
        }
        // 2.检查用户是否被锁定
        String lockKey = "login:lock:" + loginDTO.getUsername();
        Boolean isLocked = redisTemplate.hasKey(lockKey);
        if (isLocked) {
            long remainTime = redisTemplate.getExpire(lockKey, TimeUnit.SECONDS);
            return Result.error(400, "用户已被锁定，剩余" + remainTime + "秒后可重试");
        }

        // 3.根据用户名或手机号查询用户
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", loginDTO.getUsername())
                .or()
                .eq("phone", loginDTO.getUsername());
        User user = baseMapper.selectOne(queryWrapper);

        // 4.验证密码
        boolean passwordValid = user != null && passwordEncoder.matches(loginDTO.getPassword(), user.getPassword());
        if (!passwordValid) {
            String failCountKey = "login:fail:" + loginDTO.getUsername();
            Long failCount = redisTemplate.boundValueOps(failCountKey).increment();
            redisTemplate.expire(failCountKey, 1, TimeUnit.HOURS);

            if (failCount >= 3) {
                // 超过3次失败，计算锁定时间
                long lockTime = (failCount - 2) * 60; // 从第3次开始，每次增加1分钟
                redisTemplate.opsForValue().set(lockKey, "locked", lockTime, TimeUnit.SECONDS);
                return Result.error(400, "密码错误次数过多，账户已被锁定" + (lockTime / 60) + "分钟");
            }

            return Result.error(400, "用户名或密码错误，剩余" + (3 - failCount) + "次机会");
        }

        // 5.验证用户状态
        if (user.getStatus() == 0) {
            return Result.error(400, "用户已被禁用");
        }

        //6.使用springSecurity 获取权限并存入 SecurityContext
        List<String> permissions = permissionMapper.getPermsByUserId(user.getId());
        List<SimpleGrantedAuthority> authorities = permissions.stream().map(SimpleGrantedAuthority::new).toList();

        // 6.1. 将权限存入 Redis (Key 设计：login:permissions:用户名)
        String permKey = "login:permissions:" + user.getUsername();
        try {
            String permJson = objectMapper.writeValueAsString(permissions);
            redisTemplate.opsForValue().set(permKey, permJson, 24, TimeUnit.HOURS);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }

        // 6.2 手动创建认证信息，让 @PreAuthorize 能够生效
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(user.getUsername(), null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);

        // 7 .登录成功，清除失败次数记录
        String failCountKey = "login:fail:" + loginDTO.getUsername();
        redisTemplate.delete(failCountKey);

        // 8.更新最后登录时间
        user.setLastLoginTime(LocalDateTime.now());
        baseMapper.updateById(user);

        // 9.生成JWT令牌，存入redis
        // 9.1获得用户role
        List<String> RoleKeys = userRoleMapper.selectRoleKeysByUserId(user.getId());
        System.out.println(RoleKeys);
        String token = jwtUtil.generateAccessToken(user.getId(), user.getUsername(), user.getHotelId(), RoleKeys, permissions);
        redisTemplate.opsForValue()
                .set("token:" + loginDTO.getUsername(), token,
                        jwtConfig.getAccessTokenExpiration(),
                        TimeUnit.MILLISECONDS);
        // 9.生成JWT令牌
        return Result.success("登录成功").put("token", token).put("user", user).put("RoleKeys", RoleKeys);
    }

    @Override
    public Result register(RegisterDTO registerDTO) {
        String username = registerDTO.getUsername();
        String password = registerDTO.getPassword();
        String rePassword = registerDTO.getRePassword();
        String captchaCode = registerDTO.getCaptcha();
        String captchaId = registerDTO.getCaptchaKey();

        if (!validateCaptcha(captchaId, captchaCode)) {
            return Result.error(400, "验证码错误或已过期");
        }

        User user = baseMapper.selectOne(new QueryWrapper<User>().eq("username", username));
        if (user != null) {
            return Result.error(400, "用户名已存在");
        }

        if (!rePassword.equals(password)) {
            return Result.error(400, "两次密码不一致");
        }
        User u = new User();
        u.setPassword(passwordEncoder.encode(password));
        u.setUsername(username);

        boolean success = baseMapper.insert(u) > 0;
        if (success) {
            return Result.success("注册成功");
        }
        return Result.error(400, "注册失败");
    }

    @Override
    public void logout(Long userId, String token) {
        User user = baseMapper.selectById(userId);

        redisTemplate.delete("token:" + user.getUsername());

        this.update(user, new QueryWrapper<User>().eq("id", userId));
    }


    @Override
    public boolean addPoints(Long userId, Double amount) {
        // 查询用户
        User user = baseMapper.selectById(userId);
        if (user == null) {
            return false;
        }

        Integer pointsToAdd = (int) Math.floor(amount);

        Integer currentPoints = user.getPoints() == null ? 0 : user.getPoints();
        user.setPoints(currentPoints + pointsToAdd);
        user.setUpdateTime(LocalDateTime.now());

        return baseMapper.updateById(user) > 0;
    }


    private boolean validateCaptcha(String captchaKey, String captcha) {
        String key = "captcha:" + captchaKey;
        String code = redisTemplate.opsForValue().get(key); // 直接获取

        if (code == null || !code.equalsIgnoreCase(captcha)) { // 忽略大小写
            return false;
        }

        redisTemplate.delete(key);
        return true;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePoints(Long userId, String orderNo, Double points, Integer type) {
        // 1. 构造流水记录
        PointHistory history = new PointHistory();
        history.setUserId(userId);
        history.setOrderNo(orderNo);
        history.setPoints(Math.abs(points));
        history.setType(type);
        history.setDescription(type == 1 ? "订单支付赠送" : "订单取消扣减");

        // 2. 保存流水（利用数据库唯一索引 uk_order_type 实现幂等）
        // 如果重复消费，这里会抛出 DuplicateKeyException，触发事务回滚
        pointHistoryMapper.insert(history);

        // 3. 更新用户总积分
        // 使用 SQL 行锁确保并发安全：UPDATE users SET points = points + #{val} WHERE id = #{id}
        // 如果是扣减，val 为负数
        Double changeValue = (type == 1) ? Math.abs(points) : -Math.abs(points);

        boolean success = this.update()
                .setSql("points = points + " + changeValue)
                .eq("id", userId)
                .gt(type == 2, "points", Math.abs(changeValue) - 0.01)
                .update();

        if (!success && type == 2) {
            throw new RuntimeException("积分不足，回滚失败");
        }
    }


    /**
     * 初始化酒店管理员及相关配套
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void initHotelManagerAccount(ManagerCreateDTO dto) {
        log.info("执行 Service 逻辑：初始化酒店管理员. 酒店ID: {}", dto.getHotelId());

        // 1. 创建用户记录
        User manager = new User();
        String username = "hotel_" + dto.getPhone();
        manager.setUsername(username);
        manager.setPassword(passwordEncoder.encode("123456"));
        manager.setPhone(dto.getPhone());
        manager.setHotelId(dto.getHotelId()); // 租户绑定
        manager.setStatus(1);
        this.save(manager);

        // 2. 查询并绑定角色
        Long roleId = roleMapper.selectRoleIdByCode("HOTEL_MANAGER");
        if (roleId == null) {
            throw new RuntimeException("系统配置错误：未找到 HOTEL_MANAGER 角色");
        }

        UserRole userRole = new UserRole();
        userRole.setUserId(manager.getId());
        userRole.setRoleId(roleId);
        userRoleMapper.insert(userRole);

        // 3. 构造并发送通知
        String title = "酒店入驻审核通过";
        String content = String.format("您的入驻申请已通过！账号：%s，初始密码：123456。请尽快登录管理后台。", username);
        this.createAndSendNotification(dto.getApplyUserId(), title, content);
    }

    /**
     * 统一通知发送逻辑
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createAndSendNotification(Long userId, String title, String content) {
        // 1. 数据库持久化（你的原始逻辑）
        Notification notice = new Notification();
        notice.setUserId(userId);
        notice.setTitle(title);
        notice.setContent(content);
        notice.setType((byte) 3);
        notice.setStatus((byte) 0);
        notificationMapper.insert(notice);

        // 2. 增加实时推送逻辑
        Map<String, String> msgMap = new HashMap<>();
        msgMap.put("title", title);
        msgMap.put("content", content);
        String wsMessage = null; // 自动处理转义
        try {
            wsMessage = objectMapper.writeValueAsString(msgMap);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        myWebSocketHandler.sendMessage(userId, wsMessage);
    }


    /**
     * 查询通知分页
     */
    @Override
    public PageUtils queryNotificationPage(Long userId, long pageNum, long pageSize) {
        // 1. 构建 MyBatis-Plus 分页对象
        Page<Notification> page = new Page<>(pageNum, pageSize);

        // 2. 查询条件：按用户ID查，并按时间倒序排列（最新的在最前面）
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId)
                .orderByDesc(Notification::getCreateTime);

        IPage<Notification> pageRes = notificationMapper.selectPage(page, wrapper);

        // 3. 使用你的 PageUtils 包装结果返回
        return new PageUtils(pageRes);
    }


    /**
     * 标记通知为已读
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markNotificationAsRead(Long id) {
        Notification notice = new Notification();
        notice.setId(id);
        notice.setStatus((byte) 1);
        notificationMapper.updateById(notice);
    }


    /**
     * 标记所有通知为已读
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAllNotificationsAsRead(Long userId) {
        Notification notice = new Notification();
        notice.setStatus((byte) 1);

        LambdaUpdateWrapper<Notification> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Notification::getUserId, userId)
                .eq(Notification::getStatus, (byte) 0);

        notificationMapper.update(notice, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAnyRole('ADMIN', 'HOTEL_MANAGER')")
    public Result sendNotification(NotificationSendDTO dto) {
        try {
            // 1. 获取当前用户信息
            User currentUser = getCurrentUser();
            if (currentUser == null) {
                return Result.error(401, "用户未登录");
            }

            // 2. 验证发送权限和消息类型
            String currentRole = getCurrentUserRole();
            if (!validateSendPermission(currentRole, dto.getType())) {
                return Result.error(403, "无权限发送此类型消息");
            }

            // 3. 获取目标用户ID列表
            List<Long> targetUserIds = getTargetUserIds(currentUser, currentRole, dto);
            if (targetUserIds.isEmpty()) {
                return Result.error(400, "未找到符合条件的接收用户");
            }

            // 4. 批量创建通知记录
            List<Notification> notifications = new ArrayList<>();
            LocalDateTime now = LocalDateTime.now();

            for (Long userId : targetUserIds) {
                Notification notice = new Notification();
                notice.setUserId(userId);
                notice.setSenderId(currentUser.getId());
                notice.setSenderRole(currentRole);
                notice.setTitle(dto.getTitle());
                notice.setContent(dto.getContent());
                notice.setType(dto.getType());
                notice.setStatus((byte) 0);
                notice.setPriority(dto.getPriority() != null ? dto.getPriority().byteValue() : (byte) 0);
                notice.setSendTime(now);
                notice.setCreateTime(now);
                notifications.add(notice);
            }

            // 5. 批量插入
            if (!notifications.isEmpty()) {
                for (Notification notice : notifications) {
                    notificationMapper.insert(notice);

                    // 6. 发送WebSocket通知
                    sendWebSocketNotification(notice.getUserId(), notice);
                }

                log.info("用户 {} (角色: {}) 发送了 {} 条通知",
                        currentUser.getUsername(), currentRole, notifications.size());

                return Result.success("发送成功，共发送" + notifications.size() + "条消息");
            }

            return Result.error(500, "发送失败");

        } catch (Exception e) {
            log.error("发送通知失败", e);
            return Result.error(500, "发送失败: " + e.getMessage());
        }
    }

    @Override
    public Result getSenderInfo() {
        try {
            User currentUser = getCurrentUser();
            if (currentUser == null) {
                return Result.error(401, "用户未登录");
            }

            String currentRole = getCurrentUserRole();
            Map<String, Object> info = new HashMap<>();
            info.put("role", currentRole);
            info.put("userId", currentUser.getId());
            info.put("username", currentUser.getUsername());

            if (currentUser.getHotelId() != null) {
                info.put("hotelId", currentUser.getHotelId());
            }

            // 根据角色设置发送权限
            if (RoleConstants.ADMIN.equals(currentRole)) {
                info.put("canSend", true);
                info.put("sendOptions", Arrays.asList(
                        createOption("ALL", "全部用户", "发送给所有系统用户"),
                        createOption("HOTEL_MANAGERS", "酒店管理员", "发送给所有酒店管理员"),
                        createOption("USERS", "普通用户", "发送给所有普通用户"),
                        createOption("SPECIFIC", "指定用户", "手动选择接收用户")
                ));
                info.put("messageTypes", Arrays.asList(
                        createMessageType(1, "系统通知", "Bell"),
                        createMessageType(2, "平台公告", "MessageBox"),
                        createMessageType(3, "审核结果", "DocumentChecked"),
                        createMessageType(4, "紧急通知", "Warning")
                ));

            } else if (RoleConstants.HOTEL_MANAGER.equals(currentRole)) {
                info.put("canSend", true);
                info.put("sendOptions", Arrays.asList(
                        createOption("HOTEL_USERS", "本酒店用户", "发送给本酒店所有用户"),
                        createOption("SPECIFIC", "指定用户", "手动选择本酒店接收用户")
                ));
                info.put("messageTypes", Arrays.asList(
                        createMessageType(5, "酒店通知", "OfficeBuilding"),
                        createMessageType(6, "订单通知", "ShoppingCart"),
                        createMessageType(7, "服务提醒", "Service")
                ));

                // 获取酒店用户统计
                if (currentUser.getHotelId() != null) {
                    int hotelUserCount = Math.toIntExact(userMapper.selectCount(
                            new LambdaQueryWrapper<User>()
                                    .eq(User::getHotelId, currentUser.getHotelId())
                                    .eq(User::getStatus, 1)
                    ));
                    info.put("hotelUserCount", hotelUserCount);
                }

            } else {
                info.put("canSend", false);
                info.put("sendOptions", Collections.emptyList());
                info.put("messageTypes", Collections.emptyList());
            }

            return Result.success(info);

        } catch (Exception e) {
            log.error("获取发送方信息失败", e);
            return Result.error(500, "获取信息失败");
        }
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN', 'HOTEL_MANAGER')")
    public Result searchUsers(String keyword) {
        try {
            User currentUser = getCurrentUser();
            String currentRole = getCurrentUserRole();

            List<User> users;

            if (RoleConstants.ADMIN.equals(currentRole)) {
                // ADMIN可以搜索所有用户
                users = baseMapper.selectList(
                        new LambdaQueryWrapper<User>()
                                .and(wrapper -> wrapper
                                        .like(User::getUsername, keyword)
                                        .or()
                                        .like(User::getPhone, keyword)
                                )
                                .eq(User::getStatus, 1)
                                .last("LIMIT 50")
                );
            } else if (RoleConstants.HOTEL_MANAGER.equals(currentRole)) {
                // HOTEL_MANAGER只能搜索自己酒店的用户
                if (currentUser.getHotelId() == null) {
                    return Result.error(400, "酒店管理员未绑定酒店");
                }

                users = baseMapper.selectList(
                        new LambdaQueryWrapper<User>()
                                .eq(User::getHotelId, currentUser.getHotelId())
                                .eq(User::getStatus, 1)
                                .and(wrapper -> wrapper
                                        .like(User::getUsername, keyword)
                                        .or()
                                        .like(User::getPhone, keyword)
                                )
                                .last("LIMIT 50")
                );
            } else {
                return Result.error(403, "无权限搜索用户");
            }

            // 获取用户角色信息
            List<Map<String, Object>> result = new ArrayList<>();
            for (User user : users) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", user.getId());
                item.put("username", user.getUsername());
                item.put("phone", user.getPhone());

                // 获取用户角色
                List<String> roles = userRoleMapper.selectRoleKeysByUserId(user.getId());
                if (roles != null && !roles.isEmpty()) {
                    item.put("role", roles.get(0)); // 取第一个角色
                }

                result.add(item);
            }

            return Result.success(result);

        } catch (Exception e) {
            log.error("搜索用户失败", e);
            return Result.error(500, "搜索失败");
        }
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN', 'HOTEL_MANAGER')")
    public Result getSendStats() {
        try {
            User currentUser = getCurrentUser();
            String currentRole = getCurrentUserRole();

            Map<String, Object> stats = new HashMap<>();
            LocalDateTime todayStart = LocalDateTime.now().with(LocalTime.MIN);

            if (RoleConstants.ADMIN.equals(currentRole)) {
                // ADMIN查看所有发送统计
                Long todaySent = notificationMapper.selectCount(
                        new LambdaQueryWrapper<Notification>()
                                .ge(Notification::getCreateTime, todayStart)
                                .eq(Notification::getSenderRole, RoleConstants.ADMIN)
                );

                Long totalSent = notificationMapper.selectCount(
                        new LambdaQueryWrapper<Notification>()
                                .eq(Notification::getSenderRole, RoleConstants.ADMIN)
                );

                Long todayRead = notificationMapper.selectCount(
                        new LambdaQueryWrapper<Notification>()
                                .ge(Notification::getCreateTime, todayStart)
                                .eq(Notification::getSenderRole, RoleConstants.ADMIN)
                                .eq(Notification::getStatus, 1)
                );

                stats.put("todaySent", todaySent != null ? todaySent : 0);
                stats.put("totalSent", totalSent != null ? totalSent : 0);
                stats.put("todayRead", todayRead != null ? todayRead : 0);
                stats.put("todayReadRate", todaySent > 0 ?
                        String.format("%.1f", todayRead * 100.0 / todaySent) : "0.0");

            } else if (RoleConstants.HOTEL_MANAGER.equals(currentRole)) {
                // HOTEL_MANAGER只查看自己的发送统计
                Long todaySent = notificationMapper.selectCount(
                        new LambdaQueryWrapper<Notification>()
                                .ge(Notification::getCreateTime, todayStart)
                                .eq(Notification::getSenderId, currentUser.getId())
                );

                Long totalSent = notificationMapper.selectCount(
                        new LambdaQueryWrapper<Notification>()
                                .eq(Notification::getSenderId, currentUser.getId())
                );

                Long todayRead = notificationMapper.selectCount(
                        new LambdaQueryWrapper<Notification>()
                                .ge(Notification::getCreateTime, todayStart)
                                .eq(Notification::getSenderId, currentUser.getId())
                                .eq(Notification::getStatus, 1)
                );

                stats.put("todaySent", todaySent != null ? todaySent : 0);
                stats.put("totalSent", totalSent != null ? totalSent : 0);
                stats.put("todayRead", todayRead != null ? todayRead : 0);
                stats.put("todayReadRate", todaySent > 0 ?
                        String.format("%.1f", todayRead * 100.0 / todaySent) : "0.0");
            }

            return Result.success(stats);

        } catch (Exception e) {
            log.error("获取发送统计失败", e);
            return Result.error(500, "获取统计失败");
        }
    }

    // UserService.java
    @Override
    public PageUtils queryHotelManagers(Map<String, Object> params) {
        // 获取分页参数
        long pageNum = PageUtils.getPageNum(params);
        long pageSize = PageUtils.getPageSize(params);
        String keyword = (String) params.get("keyword");
        Integer status = (Integer) params.get("status");

        // 创建分页对象
        Page<User> page = Page.of(pageNum, pageSize);

        // 构建查询条件
        QueryWrapper<User> wrapper = new QueryWrapper<>();

        // 添加搜索条件
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like("username", keyword)
                    .or().like("phone", keyword)
                    .or().like("email", keyword)
                    .or().like("real_name", keyword));
        }
        // 状态筛选
        if (status != null) {
            wrapper.eq("status", status);
        }

        // 排序
        wrapper.orderByDesc("create_time");

        // 执行分页查询
        Page<User> resultPage = userMapper.selectHotelManagerPage(page, wrapper);

        // 转换为VO列表
        List<UserVO> voList = resultPage.getRecords().stream()
                .map(user -> {
                    UserVO vo = new UserVO();
                    BeanUtils.copyProperties(user, vo);
                    vo.setId(user.getId().toString());
                    vo.setHotelId(user.getHotelId().toString());
                    return vo;
                })
                .collect(Collectors.toList());

        // 创建新的 PageUtils，传入 VO 列表
        return new PageUtils((int) resultPage.getTotal(), (int) pageSize, (int) pageNum, voList);
    }

    @Override
    public boolean updateUserStatus(Long userId, Integer status) {
        User user = new User();
        user.setId(userId);
        user.setStatus(status);
        user.setUpdateTime(LocalDateTime.now());
        System.out.println( userMapper.updateById(user));
        return userMapper.updateById(user) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean bindHotelId(Long userId, Long hotelId) {
        try {
            log.info("开始绑定酒店：userId={}, hotelId={}", userId, hotelId);

            // 1. 验证用户是否存在且是酒店管理员
            User user = this.getById(userId);
            if (user == null) {
                log.error("用户不存在：userId={}", userId);
                return false;
            }

            // 检查用户是否为酒店管理员
            boolean isHotelManager = user.getHotelId() > 0;
            if (!isHotelManager) {
                log.error("用户不是酒店管理员：userId={}", userId);
                return false;
            }

            // 2.验证酒店合法性
            boolean flag=hotelClient.validatedHotel(hotelId);

            if(!flag){
                throw new RuntimeException("酒店不合法！");
            }

            // 3. 更新用户酒店绑定信息
            User updateUser = new User();
            updateUser.setId(userId);
            updateUser.setHotelId(hotelId);
            updateUser.setUpdateTime(LocalDateTime.now());

            boolean success = this.updateById(updateUser);

            if (success) {
                String operation = hotelId != null ? "绑定" : "解绑";
                log.info("{}酒店成功：userId={}, hotelId={}", operation, userId, hotelId);
            }

            return success;
        } catch (Exception e) {
            log.error("绑定酒店异常：userId={}, hotelId={}, error={}",
                    userId, hotelId, e.getMessage(), e);
            throw new RuntimeException("绑定酒店失败", e);
        }
    }


    // ==================== 私有辅助方法 ====================

    /**
     * 获取当前登录用户
     */
    private User getCurrentUser() {
        // 先从UserContext获取（支持内部调用）
        Long userId = UserContext.getUserId();
        if (userId != null) {
            return baseMapper.selectById(userId);
        }

        // 从SecurityContext获取
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }

        String username = authentication.getName();
        if (username.equals("INTERNAL_SERVICE")) {
            return null;
        }

        return baseMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username));
    }

    /**
     * 获取当前用户角色
     */
    private String getCurrentUserRole() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return RoleConstants.USER;
        }

        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(auth -> auth.startsWith("ROLE_"))
                .findFirst()
                .map(auth -> auth.replace("ROLE_", ""))
                .orElse(RoleConstants.USER);
    }

    /**
     * 验证发送权限和消息类型
     */
    private boolean validateSendPermission(String role, Byte type) {
        if (RoleConstants.ADMIN.equals(role)) {
            // ADMIN可以发送类型1-4
            return type != null && type >= 1 && type <= 4;
        } else if (RoleConstants.HOTEL_MANAGER.equals(role)) {
            // HOTEL_MANAGER可以发送类型5-7
            return type != null && type >= 5 && type <= 7;
        }
        return false;
    }

    /**
     * 获取目标用户ID列表
     */
    private List<Long> getTargetUserIds(User sender, String role, NotificationSendDTO dto) {
        String targetType = dto.getTargetType();

        switch (targetType) {
            case "ALL":
                if (RoleConstants.ADMIN.equals(role)) {
                    return userMapper.selectAllActiveUserIds();
                }
                break;

            case "HOTEL_MANAGERS":
                if (RoleConstants.ADMIN.equals(role)) {
                    return userRoleMapper.selectUserIdsByRoleKey(RoleConstants.HOTEL_MANAGER);
                }
                break;

            case "USERS":
                if (RoleConstants.ADMIN.equals(role)) {
                    return userRoleMapper.selectUserIdsByRoleKey(RoleConstants.USER);
                }
                break;

            case "HOTEL_USERS":
                if (RoleConstants.HOTEL_MANAGER.equals(role) && sender.getHotelId() != null) {
                    return baseMapper.selectList(
                            new LambdaQueryWrapper<User>()
                                    .select(User::getId)
                                    .eq(User::getHotelId, sender.getHotelId())
                                    .eq(User::getStatus, 1)
                    ).stream().map(User::getId).collect(Collectors.toList());
                }
                break;

            case "SPECIFIC":
                List<Long> userIds = dto.getUserIds();
                if (userIds != null && !userIds.isEmpty()) {
                    if (RoleConstants.ADMIN.equals(role)) {
                        return userIds;
                    } else if (RoleConstants.HOTEL_MANAGER.equals(role)) {
                        // 验证用户是否属于同一酒店
                        return validateHotelUsers(sender.getHotelId(), userIds);
                    }
                }
                break;
        }

        return Collections.emptyList();
    }

    /**
     * 验证酒店用户是否属于同一酒店
     */
    private List<Long> validateHotelUsers(Long hotelId, List<Long> userIds) {
        if (hotelId == null || userIds == null || userIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<User> users = baseMapper.selectList(
                new LambdaQueryWrapper<User>()
                        .select(User::getId)
                        .eq(User::getHotelId, hotelId)
                        .in(User::getId, userIds)
                        .eq(User::getStatus, 1)
        );

        return users.stream().map(User::getId).collect(Collectors.toList());
    }

    /**
     * 创建发送选项
     */
    private Map<String, Object> createOption(String value, String label, String description) {
        Map<String, Object> option = new HashMap<>();
        option.put("value", value);
        option.put("label", label);
        option.put("description", description);
        return option;
    }

    /**
     * 创建消息类型选项
     */
    private Map<String, Object> createMessageType(Integer value, String label, String icon) {
        Map<String, Object> type = new HashMap<>();
        type.put("value", value);
        type.put("label", label);
        type.put("icon", icon);
        return type;
    }

    /**
     * 发送WebSocket通知
     */
    private void sendWebSocketNotification(Long userId, Notification notice) {
        try {
            Map<String, Object> message = new HashMap<>();
            message.put("type", "notification");
            message.put("id", notice.getId());
            message.put("title", notice.getTitle());
            message.put("content", notice.getContent());
            message.put("messageType", notice.getType());
            message.put("priority", notice.getPriority());
            message.put("senderRole", notice.getSenderRole());
            message.put("createTime", notice.getCreateTime().toString());

            String wsMessage = objectMapper.writeValueAsString(message);
            myWebSocketHandler.sendMessage(userId, wsMessage);

            log.debug("WebSocket消息已发送到用户: {}", userId);

        } catch (Exception e) {
            log.error("WebSocket发送失败，userId: {}", userId, e);
        }
    }


}
