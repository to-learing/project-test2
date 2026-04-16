package com.jiguang.info.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 应用自定义配置属性类
 * 统一管理所有自定义配置项，避免硬编码
 * 
 * @author DewuInfo Team
 */
@Data
@Component
@ConfigurationProperties(prefix = "jiguang")
public class AppProperties {
    
    /**
     * JWT 相关配置
     */
    private JwtConfig jwt = new JwtConfig();
    
    /**
     * 微信小程序配置
     */
    private WechatConfig wechat = new WechatConfig();
    
    /**
     * 文件上传配置
     */
    private UploadConfig upload = new UploadConfig();
    
    /**
     * 限流配置
     */
    private RateLimitConfig rateLimit = new RateLimitConfig();
    
    /**
     * 内容配置
     */
    private ContentConfig content = new ContentConfig();
    
    /**
     * JWT 配置内部类
     */
    @Data
    public static class JwtConfig {
        /** JWT 密钥 */
        private String secret;
        /** access token 过期时间(小时) */
        private Integer accessTokenExpireHours = 24;
        /** refresh token 过期时间(天) */
        private Integer refreshTokenExpireDays = 7;
        /** token 前缀 */
        private String tokenPrefix = "Bearer ";
        /** header 名称 */
        private String headerName = "Authorization";
    }
    
    /**
     * 微信配置内部类
     */
    @Data
    public static class WechatConfig {
        /** 小程序 AppID */
        private String appId;
        /** 小程序 AppSecret */
        private String appSecret;
    }
    
    /**
     * 上传配置内部类
     */
    @Data
    public static class UploadConfig {
        /** 允许的文件类型 */
        private String allowedTypes = "jpg,jpeg,png,gif,webp";
        /** 最大文件大小(MB) */
        private Integer maxSize = 10;
        /** 上传路径 */
        private String path = "uploads/";
        /** 访问域名 */
        private String domain = "http://localhost:8080/api";
    }
    
    /**
     * 限流配置内部类
     */
    @Data
    public static class RateLimitConfig {
        /** 是否启用限流 */
        private Boolean enabled = true;
        /** 默认每秒请求数 */
        private Integer defaultQps = 10;
        /** 登录接口每分钟请求数 */
        private Integer loginPerMinute = 5;
    }
    
    /**
     * 内容配置内部类
     */
    @Data
    public static class ContentConfig {
        /** 非会员可查看内容字数 */
        private Integer freeContentLength = 200;
        /** 非会员可查看内容比例 */
        private Double freeContentRatio = 0.3;
    }
}
