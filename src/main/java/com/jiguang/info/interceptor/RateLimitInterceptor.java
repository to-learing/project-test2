package com.jiguang.info.interceptor;

import com.jiguang.info.common.ResultCode;
import com.jiguang.info.config.AppProperties;
import com.jiguang.info.exception.BusinessException;
import com.jiguang.info.util.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.concurrent.TimeUnit;

/**
 * 限流拦截器
 * 基于 Redis 实现接口限流
 * 
 * @author DewuInfo Team
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimitInterceptor implements HandlerInterceptor {
    
    private final RedisTemplate<String, Object> redisTemplate;
    private final AppProperties appProperties;
    
    /**
     * 限流 Redis Key 前缀
     */
    private static final String RATE_LIMIT_PREFIX = "rate_limit:";
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 如果限流未启用，直接放行
        if (!appProperties.getRateLimit().getEnabled()) {
            return true;
        }
        
        // OPTIONS 请求不限流
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        
        String uri = request.getRequestURI();
        String method = request.getMethod();
        
        // 获取客户端标识（优先使用用户ID，否则使用IP）
        String clientId = getClientId(request);
        
        // 根据不同接口设置不同限流规则
        int limit;
        int windowSeconds;
        
        if (uri.contains("/auth/login") || uri.contains("/auth/wechat-login")) {
            // 登录接口：每分钟最多请求次数
            limit = appProperties.getRateLimit().getLoginPerMinute();
            windowSeconds = 60;
        } else {
            // 默认限流：每秒请求数
            limit = appProperties.getRateLimit().getDefaultQps();
            windowSeconds = 1;
        }
        
        // 构建限流Key
        String key = RATE_LIMIT_PREFIX + method + ":" + uri + ":" + clientId;
        
        // 检查是否超过限制
        if (isRateLimited(key, limit, windowSeconds)) {
            log.warn("接口限流触发 - URI: {}, Client: {}", uri, clientId);
            throw new BusinessException(ResultCode.TOO_MANY_REQUESTS);
        }
        
        return true;
    }
    
    /**
     * 检查是否被限流
     * 
     * @param key           限流Key
     * @param limit         限制次数
     * @param windowSeconds 时间窗口（秒）
     * @return 是否被限流
     */
    private boolean isRateLimited(String key, int limit, int windowSeconds) {
        try {
            Long count = redisTemplate.opsForValue().increment(key);
            if (count != null && count == 1) {
                // 首次请求，设置过期时间
                redisTemplate.expire(key, windowSeconds, TimeUnit.SECONDS);
            }
            return count != null && count > limit;
        } catch (Exception e) {
            log.error("限流检查异常", e);
            // 异常时放行，避免影响正常请求
            return false;
        }
    }
    
    /**
     * 获取客户端标识
     * 
     * @param request HTTP请求
     * @return 客户端标识
     */
    private String getClientId(HttpServletRequest request) {
        // 优先使用用户ID
        Long userId = UserContext.getUserId();
        if (userId != null) {
            return "user:" + userId;
        }
        
        // 否则使用IP地址
        return "ip:" + getClientIp(request);
    }
    
    /**
     * 获取客户端IP地址
     * 
     * @param request HTTP请求
     * @return IP地址
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多个代理时取第一个
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
