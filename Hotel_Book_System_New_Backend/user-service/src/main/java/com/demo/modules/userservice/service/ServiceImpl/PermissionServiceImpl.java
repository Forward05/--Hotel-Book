package com.demo.modules.userservice.service.ServiceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.demo.modules.userservice.domain.entity.Permission;
import com.demo.modules.userservice.domain.vo.PermissionVO;
import com.demo.modules.userservice.mapper.PermissionMapper;
import com.demo.modules.userservice.service.PermissionService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class PermissionServiceImpl extends ServiceImpl<PermissionMapper, Permission> implements PermissionService {

    @Autowired
    private PermissionMapper permissionMapper;

    @Override
    public List<PermissionVO> getPermissionTree(Long userId) {
        // 1. 查询该用户拥有的所有权限列表
        List<PermissionVO> allMenus = permissionMapper.selectMenuVoByUserId(userId);
        if (allMenus == null || allMenus.isEmpty()) {
            return Collections.emptyList();
        }

        // 2. 将所有节点放入 Map，方便通过 ID 快速查找
        Map<Long, PermissionVO> menuMap = allMenus.stream()
                .collect(Collectors.toMap(PermissionVO::getId, menu -> menu, (k1, k2) -> k1));

        List<PermissionVO> tree = new ArrayList<>();

        // 3. 遍历组装
        for (PermissionVO menu : allMenus) {
            Long parentId = menu.getParentId();
            // 核心逻辑：如果 parentId 为 0，或者它的父节点不在当前查询结果集里，它就是“根”
            if (parentId == null || parentId == 0 || !menuMap.containsKey(parentId)) {
                tree.add(menu);
            } else {
                // 如果有父节点，将自己加入父节点的 children 列表中
                PermissionVO parent = menuMap.get(parentId);
                if (parent.getChildren() == null) {
                    parent.setChildren(new ArrayList<>());
                }
                parent.getChildren().add(menu);
            }
        }
        // 4.对根节点进行排序
        return tree.stream()
                .sorted(Comparator.comparing(PermissionVO::getId))
                .collect(Collectors.toList());
    }

    /**
     * 递归获取子节点
     */
    private List<PermissionVO> getChildren(PermissionVO root, List<PermissionVO> all) {
        return all.stream()
                .filter(menu -> menu.getParentId().equals(root.getId()))
                .map(menu -> {
                    // 继续递归寻找子节点的子节点
                    menu.setChildren(getChildren(menu, all));
                    return menu;
                })
                .collect(Collectors.toList());
    }

}
