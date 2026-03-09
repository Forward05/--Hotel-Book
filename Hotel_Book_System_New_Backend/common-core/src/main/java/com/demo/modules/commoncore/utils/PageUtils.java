package com.demo.modules.commoncore.utils;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

@Setter
@Getter
public class PageUtils {
    private long total;          // 总记录数
    private long size;           // 每页记录数
    private long current;        // 当前页码
    private long pages;          // 总页数
    private Object list;         // 分页数据

    /**
     * mybatis-plus分页
     * @param page
     */

    public PageUtils(IPage<?> page){
        this.total = page.getTotal();
        this.size = page.getSize();
        this.current = page.getCurrent();
        this.pages = page.getPages();
        this.list = page.getRecords();
    }

    /**
     * 自定义分页构造
     */
    public PageUtils(long total, long size, long current, Object list) {
        this.total = total;
        this.size = size;
        this.current = current;
        this.pages = (total + size - 1) / size; // 向上取整
        this.list = list;
    }


    /**
     * 从Map参数中获取页码
     */
    public static long getPageNum(Map<String, Object> params) {
        if (params == null) {
            return 1L;
        }
        Object pageNumObj = params.get("pageNum");
        if (pageNumObj == null) {
            return 1L;
        }
        if (pageNumObj instanceof Number) {
            return ((Number) pageNumObj).longValue();
        }
        try {
            return Long.parseLong(pageNumObj.toString().trim());
        } catch (NumberFormatException e) {
            return 1L;
        }
    }


    /**
     * 从Map参数中获取每页大小
     */
    public static long getPageSize(Map<String, Object> params) {
        if (params == null) {
            return 10L;
        }
        Object pageSizeObj = params.get("pageSize");
        if (pageSizeObj == null) {
            return 10L;
        }
        if (pageSizeObj instanceof Number) {
            return ((Number) pageSizeObj).longValue();
        }
        try {
            long size = Long.parseLong(pageSizeObj.toString().trim());
            // 限制最大分页大小，防止恶意请求（可选）
            return size > 1000 ? 1000L : (size <= 0 ? 10L : size);
        } catch (NumberFormatException e) {
            return 10L;
        }
    }

    /**
     * 转换为前端需要的Map格式
     */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>(5);
        map.put("total", total);
        map.put("size", size);
        map.put("current", current);
        map.put("pages", pages);
        map.put("list", list);
        return map;
    }
}
