package com.demo.modules.userservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.demo.modules.userservice.domain.entity.Permission;
import com.demo.modules.userservice.domain.vo.PermissionVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PermissionMapper extends BaseMapper<Permission> {
    List<String>  selectPermissionKeysByUserId(Long userId);


    List<String> getPermsByUserId(Long id);

    @Select("SELECT DISTINCT p.id, p.permission_name as permissionName, p.permission_key as permissionKey, " +
            "p.url, p.type, p.parent_id as parentId " + // 这里将 p.path 改为 p.url
            "FROM permission p " +
            "INNER JOIN role_permission rp ON p.id = rp.permission_id " +
            "INNER JOIN user_role ur ON rp.role_id = ur.role_id " +
            "WHERE ur.user_id = #{userId} AND p.type = 0 AND p.status = 1 " +
            "ORDER BY p.id ASC")
    List<PermissionVO> selectMenuVoByUserId(Long userId);
}
