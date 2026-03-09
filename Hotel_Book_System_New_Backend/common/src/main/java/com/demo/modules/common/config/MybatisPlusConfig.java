package com.demo.modules.common.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.TenantLineInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.handler.TenantLineHandler;
import com.demo.modules.commoncore.utils.UserContext;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Slf4j
@Configuration
public class MybatisPlusConfig {
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));


        interceptor.addInnerInterceptor(new TenantLineInnerInterceptor(new TenantLineHandler() {
            @Override
            public Expression getTenantId() {
                // 从 UserContext 获取当前线程绑定的 hotelId
                Long hotelId = UserContext.getHotelId();

                return new LongValue(hotelId == null ? 0 : hotelId);
            }

            @Override
            public String getTenantIdColumn() {
                // 对应数据库中的酒店 ID 列名
                return "hotel_id";
            }

            @Override
            public boolean ignoreTable(String tableName) {
                Long hotelId = UserContext.getHotelId();

                log.info("MP拦截器获得hotelId：" + hotelId);

                // 如果 hotelId 为 null，说明是 MQ 线程或系统线程，直接忽略租户过滤
                if (hotelId == null) {
                    return true;
                }

                // 如果是超级管理员 (0) 或 普通用户 (-1)，不进行 SQL 自动隔离
                if (hotelId == 0L || hotelId == -1L) {
                    return true;
                }

                // 3. 原有的公共表白名单
                List<String> commonTables = List.of(
                        "user", "role", "permission", "user_role", "role_permission"
                        , "hotel", "notification", "review_reply", "order_item", "point_history", "order_item"
                );
                return commonTables.contains(tableName.toLowerCase());
            }
        }));

        return interceptor;
    }
}
