package com.demo.modules.common.Exception;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {
    private final Integer code;

    public BusinessException(String message) {
        super(message);
        this.code = 500; // 默认业务错误状态码
    }

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }
}
