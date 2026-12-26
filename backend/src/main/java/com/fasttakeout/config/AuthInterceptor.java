package com.fasttakeout.config;

import com.fasttakeout.common.BusinessException;
import com.fasttakeout.common.ErrorCode;
import com.fasttakeout.common.RedisKeys;
import com.fasttakeout.common.UserContext;
import com.fasttakeout.util.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 双端统一登录拦截器：校验 JWT 签名 + Redis 在线态 + 角色隔离 + 滑动续期
 */
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String authHeader = request.getHeader("Authorization");
        if (!StringUtils.hasText(authHeader) || !authHeader.startsWith("Bearer ")) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }

        String token = authHeader.substring(7).trim();
        Claims claims;
        try {
            claims = jwtUtil.parseToken(token);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }

        Long userId = Long.valueOf(claims.getSubject());
        String role = claims.get("role", String.class);
        String name = claims.get("name", String.class);

        String uri = request.getRequestURI();
        boolean isAdminPath = uri.startsWith("/api/admin/");
        boolean isUserPath = uri.startsWith("/api/user/");

        if (isAdminPath && !("ADMIN".equals(role) || "STAFF".equals(role))) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        if (isUserPath && !"USER".equals(role)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        // 校验 Redis 中的登录态，支持退出登录立即失效
        String tokenKey = (isAdminPath ? RedisKeys.ADMIN_TOKEN_PREFIX : RedisKeys.USER_TOKEN_PREFIX) + token;
        String cachedUid = stringRedisTemplate.opsForValue().get(tokenKey);
        if (!StringUtils.hasText(cachedUid) || !cachedUid.equals(String.valueOf(userId))) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }

        // 滑动续期
        stringRedisTemplate.expire(tokenKey, RedisKeys.LOGIN_TOKEN_TTL);
        UserContext.set(new UserContext.LoginUser(userId, role, name));
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 必须清理 ThreadLocal，防止 Tomcat 线程复用引发串号与内存泄漏
        UserContext.clear();
    }
}
