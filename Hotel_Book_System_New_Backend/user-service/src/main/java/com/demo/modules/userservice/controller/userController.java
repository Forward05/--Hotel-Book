package com.demo.modules.userservice.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.demo.modules.commonapi.dto.ManagerCreateDTO;
import com.demo.modules.commoncore.domain.Result;
import com.demo.modules.commoncore.utils.PageUtils;
import com.demo.modules.commoncore.utils.UserContext;
import com.demo.modules.userservice.domain.dto.LoginDTO;
import com.demo.modules.userservice.domain.dto.NotificationSendDTO;
import com.demo.modules.userservice.domain.dto.RegisterDTO;
import com.demo.modules.userservice.domain.dto.UpdateUserDTO;
import com.demo.modules.userservice.domain.entity.User;
import com.demo.modules.userservice.domain.vo.UserVO;
import com.demo.modules.userservice.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.URL;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@CrossOrigin
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class userController {

    private final RedisTemplate<String, Object> redisTemplate;

    private final UserService userService;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result login(@RequestBody LoginDTO loginDTO) {
        return userService.login(loginDTO);
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result register(@RequestBody RegisterDTO registerDTO) {
        return userService.register(registerDTO);
    }


    /**
     * 获取用户信息
     */
    @GetMapping("/info/{userId}")
    public Result getUserInfo(@PathVariable Long userId) {
        User u = userService.getById(userId);
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(u, userVO);
        return Result.success(userVO);
    }


    /**
     * 更新用户信息
     */
    @PutMapping("/info/{userId}")
    public Result updateUserInfo(@PathVariable Long userId, @RequestBody UpdateUserDTO userDTO) {
        System.out.println(userDTO);
        User u = userService.getById(userId);
        BeanUtils.copyProperties(userDTO, u);
        boolean flag = userService.updateById(u);
        if (flag) {
            return Result.success("更新成功");
        }
        return Result.error(400, "更新失败");
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout/{userId}")
    public Result logout(@PathVariable Long userId, @RequestHeader("Authorization") String authorizationHeader) {
        String token = authorizationHeader.replace("Bearer ", "");
        userService.logout(userId, token);
        return Result.success();
    }

    /**
     * 更新用户头像
     */
    @PatchMapping("/updateAvatar/{id}")
    public Result updateAvatar(@PathVariable Long id, @RequestParam @URL String avatarUrl) {
        User user = userService.getById(id);
        if (user == null) {
            return Result.error(404, "用户不存在");
        }
        user.setAvatar(avatarUrl);
        if (userService.update(user, new UpdateWrapper<User>().eq("id", id))) {
            return Result.success("更新成功");
        }
        return Result.success("更新失败");
    }

    /**
     * 增加用户积分
     */
    @PostMapping("/points/add")
    public Result addPoints(@RequestParam Long userId, @RequestParam Double amount) {
        boolean result = userService.addPoints(userId, amount);
        return Result.success(result);
    }

    /**
     * 初始化管理员
     */
    @PostMapping("/inner/initHotelManager")
    public Result initHotelManager(@RequestBody ManagerCreateDTO dto) {
        userService.initHotelManagerAccount(dto);
        return Result.success();
    }

    /**
     * 单发通知
     */
    @PostMapping("/sendNotice")
    public Result sendNotice(@RequestParam Long userId,
                             @RequestParam String title,
                             @RequestParam String content) {
        userService.createAndSendNotification(userId, title, content);
        return Result.success();
    }

    /**
     * 获取当前用户的分页消息列表
     */
    @GetMapping("/notification/list")
    public Result list(@RequestParam Map<String, Object> params) {
        // 使用你的 PageUtils 处理分页参数
        long pageNum = PageUtils.getPageNum(params);
        long pageSize = PageUtils.getPageSize(params);

        // 从上下文中获取当前登录用户ID (假设你已有 UserContext)
        Long userId = UserContext.getUserId();

        PageUtils page = userService.queryNotificationPage(userId, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 标记单条消息为已读
     */
    @PutMapping("/notification/read/{id}")
    public Result markAsRead(@PathVariable Long id) {
        userService.markNotificationAsRead(id);
        return Result.success();
    }

    /**
     * 全部标记为已读
     */
    @PutMapping("/notification/readAll")
    public Result markAllRead() {
        Long userId = UserContext.getUserId();
        userService.markAllNotificationsAsRead(userId);
        return Result.success();
    }


    @PostMapping("/notification/send")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOTEL_MANAGER')")
    public Result sendNotification(@Valid @RequestBody NotificationSendDTO dto) {
        return userService.sendNotification(dto);
    }

    @GetMapping("/notification/sender/info")
    public Result getSenderInfo() {
        return userService.getSenderInfo();
    }

    @GetMapping("/notification/search/users")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOTEL_MANAGER')")
    public Result searchUsers(@RequestParam @NotBlank String keyword) {
        return userService.searchUsers(keyword);
    }

    @GetMapping("/notification/stats")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOTEL_MANAGER')")
    public Result getSendStats() {
        return userService.getSendStats();
    }

    @GetMapping("/hotel-managers")
    @PreAuthorize("hasRole('ADMIN')")
    public Result getHotelManagers(@RequestParam Map<String, Object> params) {
        PageUtils page = userService.queryHotelManagers(params);

        // 打印转换后的数据
        List<UserVO> voList = (List<UserVO>) page.getList();
        voList.forEach(vo -> {
            log.info("VO数据 - id: {} (类型: {}), hotelId: {} (类型: {})",
                    vo.getId(), vo.getId().getClass(),
                    vo.getHotelId(), vo.getHotelId().getClass());
        });

        return Result.success().put("page", page);
    }


    @PostMapping("/update-status")
    @PreAuthorize("hasRole('ADMIN')")
    public Result updateStatus(@RequestBody Map<String, Object> params) {
        log.info("params{}",params);
        Long userId = Long.valueOf(params.get("userId").toString());
        Integer status = Integer.valueOf(params.get("status").toString());

        boolean success = userService.updateUserStatus(userId, status);
        return success ? Result.success("状态更新成功") : Result.error(400, "状态更新失败");
    }

    /**
     * 绑定酒店
     */
    @PostMapping("/bind-hotel")
    @PreAuthorize("hasRole('ADMIN')")
    public Result bindHotel(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());
        Object hotelIdObj = params.get("hotelId");
        Long hotelId;
        if (hotelIdObj == null) {
            hotelId = -1L;
        }

        hotelId = Long.valueOf(hotelIdObj.toString());

        boolean success = userService.bindHotelId(userId, hotelId);

        String msg = hotelId != null ? "酒店绑定成功" : "酒店解绑成功";

        return success ? Result.success(msg) : Result.error(400, "操作失败");
    }


}
