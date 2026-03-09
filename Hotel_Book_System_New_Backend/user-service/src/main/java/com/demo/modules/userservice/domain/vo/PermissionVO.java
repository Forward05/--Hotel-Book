package com.demo.modules.userservice.domain.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class PermissionVO {
    private Long id;
    private String permissionName;
    private String permissionKey;
    private String url;
    private Integer type;
    private Long parentId;
    // 核心字段：存放子节点
    private List<PermissionVO> children = new ArrayList<>();
}
