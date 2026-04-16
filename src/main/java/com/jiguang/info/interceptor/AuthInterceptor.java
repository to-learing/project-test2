package com.jiguang.info.interceptor;

import cn.hutool.core.util.StrUtil;
import com.jiguang.info.common.ResultCode;
import com.jiguang.info.config.AppProperties;
import com.jiguang.info.entity.User;
import com.jiguang.info.exception.BusinessException;
import com.jiguang.info.service.UserService;
import com.jiguang.info.util.JwtUtil;
import com.jiguang.info.util.UserContext;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 认证拦截器
 * 验证用户身份并设置用户上下文
 * 
 * @author DewuInfo Team
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {
    
    private final JwtUtil jwtUtil;
    private final UserService userService;
    private final AppProperties appProperties;
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // OPTIONS 请求直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        
        // 获取 Authorization 头
        String authHeader = request.getHeader(appProperties.getJwt().getHeaderName());
        
        if (StrUtil.isBlank(authHeader)) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        
        // 去除 Bearer 前缀
        String token = authHeader;
        String tokenPrefix = appProperties.getJwt().getTokenPrefix();
        if (authHeader.startsWith(tokenPrefix)) {
            token = authHeader.substring(tokenPrefix.length());
        }
        
        // 解析 token 并区分过期与非法
        Claims claims;
        try {
            claims = jwtUtil.parseToken(token);
        } catch (ExpiredJwtException e) {
            log.warn("JWT 令牌已过期: {}", e.getMessage());
            throw new BusinessException(ResultCode.TOKEN_EXPIRED);
        } catch (JwtException e) {
            log.warn("JWT 令牌无效: {}", e.getMessage());
            throw new BusinessException(ResultCode.TOKEN_INVALID);
        }
        
        // 检查是否为 access token
        String tokenType = claims.get("type", String.class);
        if (!JwtUtil.TOKEN_TYPE_ACCESS.equals(tokenType)) {
            throw new BusinessException(ResultCode.TOKEN_INVALID);
        }
        
        // 获取用户ID
        Long userId = claims.get("userId", Long.class);
        
        // 查询用户信息
        User user = userService.getById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException(ResultCode.USER_DISABLED);
        }
        
        // 设置用户上下文
        UserContext.setUser(user);
        
        return true;
    }
    
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, 
                                Object handler, Exception ex) {
        // 清除用户上下文，防止内存泄漏
        UserContext.clear();
    }
}