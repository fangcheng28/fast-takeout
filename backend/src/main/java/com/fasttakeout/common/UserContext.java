package com.fasttakeout.common;

/**
 * 基于 ThreadLocal 保存当前请求的登录用户信息（拦截器写入，请求结束清理防内存泄漏）
 */
public final class UserContext {

    public record LoginUser(Long id, String role, String name) {
    }

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static Long getUserId() {
        LoginUser user = HOLDER.get();
        return user == null ? null : user.id();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
