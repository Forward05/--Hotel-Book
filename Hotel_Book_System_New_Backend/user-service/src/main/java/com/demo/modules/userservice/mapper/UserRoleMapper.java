package com.demo.modules.userservice.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.demo.modules.userservice.domain.entity.UserRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户角色关联Mapper
 */
@Mapper
public interface UserRoleMapper extends BaseMapper<UserRole> {

    /**
     * 根据用户ID查询角色ID列表
     * @param userId 用户ID
     * @return 角色ID列表
     */
    @Select("SELECT role_id FROM user_role WHERE user_id = #{userId}")
    List<Long> selectRoleIdsByUserId(Long userId);

    /**
     * 获得用户rolekey
     */
    @Select("SELECT role_key FROM role WHERE id IN (SELECT role_id FROM user_role WHERE user_id = #{userId})")
    List<String> selectRoleKeysByUserId(Long userId);


    // 在UserRoleMapper中添加：
    @Select("SELECT ur.user_id FROM user_role ur " +
            "INNER JOIN role r ON ur.role_id = r.id " +
            "WHERE r.role_key = #{roleKey}")
    List<Long> selectUserIdsByRoleKey(@Param("roleKey") String roleKey);
}

