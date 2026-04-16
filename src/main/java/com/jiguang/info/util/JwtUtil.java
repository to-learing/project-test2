package com.jiguang.info.util;

import com.jiguang.info.config.AppProperties;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具类
 * 处理 JWT 令牌的生成、验证和解析
 * 
 * @author DewuInfo Team
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtUtil {
    
    private final AppProperties appProperties;
    
    /**
     * Token 类型常量
     */
    public static final String TOKEN_TYPE_ACCESS = "access";
    public static final String TOKEN_TYPE_REFRESH = "refresh";
    
    /**
     * 获取密钥
     */
    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(appProperties.getJwt().getSecret().getBytes(StandardCharsets.UTF_8));
    }
    
    /**
     * 生成访问令牌
     * 
     * @param userId 用户ID
     * @return 访问令牌
     */
    public String generateAccessToken(Long userId) {
        return generateToken(userId, TOKEN_TYPE_ACCESS, 
                appProperties.getJwt().getAccessTokenExpireHours() * 60 * 60 * 1000L);
    }
    
    /**
     * 生成刷新令牌
     * 
     * @param userId 用户ID
     * @return 刷新令牌
     */
    public String generateRefreshToken(Long userId) {
        return generateToken(userId, TOKEN_TYPE_REFRESH, 
                appProperties.getJwt().getRefreshTokenExpireDays() * 24 * 60 * 60 * 1000L);
    }
    
    /**
     * 生成令牌
     * 
     * @param userId     用户ID
     * @param tokenType  令牌类型
     * @param expireTime 过期时间（毫秒）
     * @return JWT 令牌
     */
    private String generateToken(Long userId, String tokenType, long expireTime) {
        Date now = new Date();
        Date expireDate = new Date(now.getTime() + expireTime);
        
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("type", tokenType);
        
        return Jwts.builder()
                .claims(claims)
                .subject(String.valueOf(userId))
                .issuedAt(now)
                .expiration(expireDate)
                .signWith(getSecretKey())
                .compact();
    }
    
    /**
     * 验证令牌
     * 
     * @param token 令牌
     * @return 是否有效
     */
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (ExpiredJwtException e) {
            log.warn("JWT 令牌已过期: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.warn("JWT 令牌格式错误: {}", e.getMessage());
        } catch (SecurityException e) {
            log.warn("JWT 签名验证失败: {}", e.getMessage());
        } catch (Exception e) {
            log.warn("JWT 令牌验证失败: {}", e.getMessage());
        }
        return false;
    }
    
    /**
     * 解析令牌获取声明
     * 
     * @param token 令牌
     * @return 声明
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(getSecretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
    
    /**
     * 从令牌获取用户ID
     * 
     * @param token 令牌
     * @return 用户ID
     */
    public Long getUserIdFromToken(String token) {
        Claims claims = parseToken(token);
        return claims.get("userId", Long.class);
    }
    
    /**
     * 从令牌获取类型
     * 
     * @param token 令牌
     * @return 令牌类型
     */
    public String getTokenType(String token) {
        Claims claims = parseToken(token);
        return claims.get("type", String.class);
    }
    
    /**
     * 检查令牌是否即将过期（剩余时间小于1小时）
     * 
     * @param token 令牌
     * @return 是否即将过期
     */
    public boolean isTokenExpiringSoon(String token) {
        try {
            Claims claims = parseToken(token);
            Date expiration = claims.getExpiration();
            // 剩余时间小于1小时
            return expiration.getTime() - System.currentTimeMillis() < 3600000;
        } catch (Exception e) {
            return true;
        }
    }
    
    /**
     * 获取令牌剩余有效时间（秒）
     * 
     * @param token 令牌
     * @return 剩余秒数
     */
    public long getTokenRemainingTime(String token) {
        try {
            Claims claims = parseToken(token);
            Date expiration = claims.getExpiration();
            return (expiration.getTime() - System.currentTimeMillis()) / 1000;
        } catch (Exception e) {
            return 0;
        }
    }
}
