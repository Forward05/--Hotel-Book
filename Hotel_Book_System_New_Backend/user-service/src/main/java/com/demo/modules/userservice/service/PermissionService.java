package com.demo.modules.userservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.demo.modules.userservice.domain.entity.Permission;
import com.demo.modules.userservice.domain.vo.PermissionVO;

import java.util.List;

public interface PermissionService extends IService<Permission> {

    List<PermissionVO> getPermissionTree(Long userId);
}
