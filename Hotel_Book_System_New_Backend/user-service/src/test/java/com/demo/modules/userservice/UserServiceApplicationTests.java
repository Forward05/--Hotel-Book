package com.demo.modules.userservice;

import com.demo.modules.userservice.domain.vo.PermissionVO;
import com.demo.modules.userservice.mapper.UserRoleMapper;
import com.demo.modules.userservice.service.PermissionService;
import com.demo.modules.userservice.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
class UserServiceApplicationTests {
    @Autowired
    private PermissionService permissionService;


    @Autowired
    private UserRoleMapper userRoleMapper;

    @Test
    void contextLoads() {
    }

    @Test
    void menu() {
//        for (PermissionVO permissionVO : permissionService.getPermissionTree()) {
//            System.out.println(permissionVO);
//        }
        List<String> strings = userRoleMapper.selectRoleKeysByUserId(1L);
        if(strings.isEmpty()){
            System.out.println("Role:null");
        }
        for (String string : strings) {
            System.out.println("Role:"+string);
        }
    }

}
