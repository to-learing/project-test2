package com.jiguang.info.util;

import com.jiguang.info.entity.User;

/**
 * 用户上下文工具类
 * 使用 ThreadLocal 存储当前请求的用户信息
 * 
 * @author DewuInfo Team
 */
public class UserContext {
    
    /**
     * 当前用户 ThreadLocal
     */
    private static final ThreadLocal<User> USER_HOLDER = new ThreadLocal<>();
    
    /**
     * 当前用户ID ThreadLocal
     */
    private static final ThreadLocal<Long> USER_ID_HOLDER = new ThreadLocal<>();
    
    /**
     * 设置当前用户
     * 
     * @param user 用户信息
     */
    public static void setUser(User user) {
        USER_HOLDER.set(user);
        if (user != null) {
            USER_ID_HOLDER.set(user.getId());
        }
    }
    
    /**
     * 设置当前用户ID
     * 
     * @param userId 用户ID
     */
    public static void setUserId(Long userId) {
        USER_ID_HOLDER.set(userId);
    }
    
    /**
     * 获取当前用户
     * 
     * @return 用户信息
     */
    public static User getUser() {
        return USER_HOLDER.get();
    }
    
    /**
     * 获取当前用户ID
     * 
     * @return 用户ID
     */
    public static Long getUserId() {
        return USER_ID_HOLDER.get();
    }
    
    /**
     * 判断用户是否已登录
     * 
     * @return 是否已登录
     */
    public static boolean isLoggedIn() {
        return USER_ID_HOLDER.get() != null;
    }
    
    /**
     * 判断当前用户是否为会员
     * 
     * @return 是否为会员
     */
    public static boolean isMember() {
        User user = USER_HOLDER.get();
        return user != null && user.getIsMember() != null && user.getIsMember() == 1;
    }
    
    /**
     * 清除当前用户信息
     * 必须在请求结束时调用，防止内存泄漏
     */
    public static void clear() {
        USER_HOLDER.remove();
        USER_ID_HOLDER.remove();
    }
}
