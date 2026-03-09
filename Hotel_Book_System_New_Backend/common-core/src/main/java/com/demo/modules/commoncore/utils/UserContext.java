package com.demo.modules.commoncore.utils;

public class UserContext {
    private static final ThreadLocal<Long> USER_ID_CONTEXT = new ThreadLocal<>();
    private static final ThreadLocal<Long> HOTEL_ID_HOLDER = new ThreadLocal<>();

    /**
     * 设置用户ID
     * @param userId 用户ID
     */
    public static void setUserId(Long userId) {
        USER_ID_CONTEXT.set(userId);
    }

    /**
     * 获取用户ID
     * @return 用户ID
     */
    public static Long getUserId() {
        return USER_ID_CONTEXT.get();
    }

    /**
     * 设置酒店ID
     * @param hotelId 酒店ID
     */
    public static void setHotelId(Long hotelId) { HOTEL_ID_HOLDER.set(hotelId); }

    /**
     * 获取酒店ID
     * @return 酒店ID
     */
    public static Long getHotelId() { return HOTEL_ID_HOLDER.get(); }


    /**
     * 清除用户ID，防止内存泄漏
     * 必须在请求结束时调用
     */
    public static void clear() {

        USER_ID_CONTEXT.remove();
        HOTEL_ID_HOLDER.remove();
    }

    /**
     * 检查用户是否已登录
     * @return 是否已登录
     */
    public static boolean isLogin() {
        return USER_ID_CONTEXT.get() != null;
    }

}