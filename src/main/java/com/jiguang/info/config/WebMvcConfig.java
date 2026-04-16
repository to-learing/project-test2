package com.jiguang.info.config;

import com.jiguang.info.interceptor.AuthInterceptor;
import com.jiguang.info.interceptor.RateLimitInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置类
 * 配置拦截器、静态资源等
 * 
 * @author DewuInfo Team
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {
    
    private final AuthInterceptor authInterceptor;
    private final RateLimitInterceptor rateLimitInterceptor;
    private final AppProperties appProperties;
    
    /**
     * 配置拦截器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 限流拦截器 - 所有请求
        registry.addInterceptor(rateLimitInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/doc.html",
                        "/webjars/**",
                        "/swagger-resources/**",
                        "/v3/api-docs/**"
                );
        
        // 认证拦截器 - 需要登录的接口
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        // 公开接口
                        "/auth/login",
                        "/auth/wechat-login",
                        "/auth/refresh-token",
                        "/cases/list",
                        "/cases/detail/**",
                        "/trends/list",
                        "/trends/detail/**",
                        "/hot-methods/list",
                        "/hot-methods/detail/**",
                        // 分类数据
                        "/categories/**",
                        // 静态资源
                        "/uploads/**",
                        // API文档
                        "/doc.html",
                        "/webjars/**",
                        "/swagger-resources/**",
                        "/v3/api-docs/**"
                );
    }
    
    /**
     * 配置静态资源映射
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 上传文件访问路径映射
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + appProperties.getUpload().getPath());
    }
}
