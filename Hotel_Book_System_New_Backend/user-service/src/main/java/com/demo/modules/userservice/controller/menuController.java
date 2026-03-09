package com.demo.modules.userservice.controller;

import com.demo.modules.commoncore.domain.Result;
import com.demo.modules.userservice.domain.vo.PermissionVO;
import com.demo.modules.userservice.service.PermissionService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class menuController {
    private final PermissionService permissionService;

    @GetMapping("/menus")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_HOTEL_MANAGER')")
    public Result getMenus(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("CURRENT_USER_ID");

        List<PermissionVO> menuTree = permissionService.getPermissionTree(userId);
        return Result.success(menuTree);
    }
}
