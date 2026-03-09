package com.demo.modules.common.GlobalExceptionHandler;

import com.demo.modules.commoncore.domain.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 捕获 Spring Security 权限不足异常
     */
    @ExceptionHandler(AccessDeniedException.class)
    public Result handleAccessDeniedException(AccessDeniedException e) {
        log.warn("权限校验失败: {}", e.getMessage());
        return Result.error(403, "对不起，您没有权限访问该资源");
    }

    /**
     * 捕获其他业务异常或运行时异常
     */
    @ExceptionHandler(RuntimeException.class)
    public Result handleRuntimeException(RuntimeException e) {
        log.error("系统运行异常: ", e);
        return Result.error(500, e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public Result handleException(Exception e) {
        log.error("系统捕获到异常：", e); // 这一行会在控制台打印完整的红色堆栈信息
        return Result.error(500,e.getMessage());
    }
}
