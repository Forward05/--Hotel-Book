package com.demo.modules.userservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.demo.modules.userservice.domain.entity.Role;
import lombok.Data;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface RoleMapper extends BaseMapper<Role> {

    @Select("SELECT id FROM role WHERE role_key = #{roleKey} AND status = 1 LIMIT 1")
    Long selectRoleIdByCode(String roleKey);
}
