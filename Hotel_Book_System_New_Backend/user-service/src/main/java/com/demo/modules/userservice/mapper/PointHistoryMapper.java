package com.demo.modules.userservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.demo.modules.userservice.domain.entity.PointHistory;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PointHistoryMapper extends BaseMapper<PointHistory> {
}
