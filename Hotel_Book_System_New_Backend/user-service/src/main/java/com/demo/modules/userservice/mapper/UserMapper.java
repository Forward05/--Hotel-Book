package com.demo.modules.userservice.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.demo.modules.userservice.domain.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    // 在UserMapper中添加：
    @Select("SELECT id FROM user WHERE status = 1")
    List<Long> selectAllActiveUserIds();


    @Select("SELECT u.* FROM `user` u " +
            "WHERE u.id IN ( " +
            "  SELECT ur.user_id FROM user_role ur " +
            "  JOIN role r ON ur.role_id = r.id " +
            "  WHERE r.role_key = 'HOTEL_MANAGER' " +
            ") " +
            "${ew.customSqlSegment}")
    Page<User> selectHotelManagerPage(Page<User> page,
                                      @Param(Constants.WRAPPER) QueryWrapper<User> wrapper);

}
