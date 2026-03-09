package com.demo.modules.userservice.service.ServiceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.demo.modules.userservice.domain.entity.LoginUser;
import com.demo.modules.userservice.domain.entity.User;
import com.demo.modules.userservice.mapper.PermissionMapper;
import com.demo.modules.userservice.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private PermissionMapper permissionMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 1. 查询用户信息
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null) throw new UsernameNotFoundException("用户不存在");

        // 2. 查询权限标识 (这里执行我们之前讨论过的三表关联 SQL)
        List<String> perms = permissionMapper.selectPermissionKeysByUserId(user.getId());

        // 3. 返回安全用户对象
        return new LoginUser(user, perms);
    }
}
