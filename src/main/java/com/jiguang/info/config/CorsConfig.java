package com.jiguang.info.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.Arrays;
import java.util.Collections;

/**
 * 跨域配置类
 * 配置 CORS 策略，允许小程序端跨域访问
 * 
 * @author DewuInfo Team
 */
@Configuration
public class CorsConfig {
    
    /**
     * 配置 CORS 过滤器
     * 
     * @return CorsFilter 跨域过滤器
     */
    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        
        // 允许的请求来源（生产环境应配置具体域名）
        config.setAllowedOriginPatterns(Collections.singletonList("*"));
        
        // 允许携带凭证（cookies等）
        config.setAllowCredentials(true);
        
        // 允许的请求方法
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        
        // 允许的请求头
        config.setAllowedHeaders(Arrays.asList(
                "Authorization",
                "Content-Type",
                "X-Requested-With",
                "Accept",
                "Origin",
                "Access-Control-Request-Method",
                "Access-Control-Request-Headers",
                "X-Token",
                "X-Refresh-Token"
        ));
        
        // 暴露的响应头
        config.setExposedHeaders(Arrays.asList(
                "Authorization",
                "X-Token",
                "X-Refresh-Token",
                "Content-Disposition"
        ));
        
        // 预检请求缓存时间（秒）
        config.setMaxAge(3600L);
        
        // 配置路径映射
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        
        return new CorsFilter(source);
    }
}
