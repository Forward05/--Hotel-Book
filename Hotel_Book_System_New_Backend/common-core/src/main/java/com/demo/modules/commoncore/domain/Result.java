package com.demo.modules.commoncore.domain;


import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class Result {

    private int code;
    private String msg;
    private Object data;
    private long timestamp;

    public Result() {
        this.timestamp = System.currentTimeMillis();
    }
    /**
     * 成功响应(无数据)
     */
    public static Result success() {
        Result result = new Result();
        result.setCode(200);
        result.setMsg("操作成功");
        return result;
    }

    /**
     * 成功响应(带数据)
     */
    public static Result success(Object data) {
        Result result = new Result();
        result.setCode(200);
        result.setMsg("操作成功");
        result.setData(data);
        return result;
    }

    /**
     * 失败响应
     */
    public static Result error(int code, String msg) {
        Result result = new Result();
        result.setCode(code);
        result.setMsg(msg);
        return result;
    }

    /**
     * 链式添加数据
     */
    public Result put(String key, Object value) {
        if (!(this.data instanceof Map)) {
            this.data = new HashMap<>();
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) this.data;
        map.put(key, value);
        return this;
    }
}