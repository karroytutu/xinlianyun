package com.fmc.erp.common.util;

import lombok.extern.slf4j.Slf4j;

/**
 * 安全工具类
 * <p>
 * 提供当前登录用户信息的获取和设置。
 * 使用ThreadLocal存储当前用户上下文，确保线程安全。
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
public class SecurityUtil {

    /**
     * 用户上下文ThreadLocal
     */
    private static final ThreadLocal<UserContext> USER_CONTEXT = new ThreadLocal<>();

    /**
     * 用户上下文类
     */
    public static class UserContext {
        /**
         * 用户ID
         */
        private Long userId;

        /**
         * 用户名
         */
        private String username;

        public UserContext(Long userId, String username) {
            this.userId = userId;
            this.username = username;
        }

        public Long getUserId() {
            return userId;
        }

        public String getUsername() {
            return username;
        }
    }

    /**
     * 设置当前用户
     * <p>
     * 通常在网关过滤器中调用，设置当前登录用户信息
     * </p>
     *
     * @param userId   用户ID
     * @param username 用户名
     */
    public static void setCurrentUser(Long userId, String username) {
        USER_CONTEXT.set(new UserContext(userId, username));
        log.debug("设置当前用户: userId={}, username={}", userId, username);
    }

    /**
     * 设置当前用户上下文
     *
     * @param userContext 用户上下文
     */
    public static void setUserContext(UserContext userContext) {
        USER_CONTEXT.set(userContext);
    }

    /**
     * 获取当前用户ID
     *
     * @return 用户ID，未登录返回null
     */
    public static Long getCurrentUserId() {
        UserContext context = USER_CONTEXT.get();
        return context != null ? context.getUserId() : null;
    }

    /**
     * 获取当前用户名
     *
     * @return 用户名，未登录返回null
     */
    public static String getCurrentUsername() {
        UserContext context = USER_CONTEXT.get();
        return context != null ? context.getUsername() : null;
    }

    /**
     * 获取当前用户上下文
     *
     * @return 用户上下文
     */
    public static UserContext getUserContext() {
        return USER_CONTEXT.get();
    }

    /**
     * 判断是否已登录
     *
     * @return true-已登录，false-未登录
     */
    public static boolean isAuthenticated() {
        return USER_CONTEXT.get() != null;
    }

    /**
     * 清除当前用户上下文
     * <p>
     * 在请求结束时调用，防止内存泄漏
     * </p>
     */
    public static void clear() {
        USER_CONTEXT.remove();
        log.debug("清除当前用户上下文");
    }

    /**
     * 获取当前用户ID（带默认值）
     *
     * @param defaultValue 默认值
     * @return 用户ID，未登录返回默认值
     */
    public static Long getCurrentUserIdOrDefault(Long defaultValue) {
        Long userId = getCurrentUserId();
        return userId != null ? userId : defaultValue;
    }

    /**
     * 获取当前用户ID（非空）
     *
     * @return 用户ID，未登录返回-1
     */
    public static Long getCurrentUserIdOrSystem() {
        return getCurrentUserIdOrDefault(-1L);
    }
}
