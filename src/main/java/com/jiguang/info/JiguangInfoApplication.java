package com.jiguang.info;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 极光密码后端服务启动类
 * 
 * @author Info Team
 * @version 1.0.0
 * @since 2024-12-24
 */
@SpringBootApplication
@MapperScan("com.jiguang.info.mapper")  // 扫描 Mapper 接口
@EnableAsync  // 启用异步任务
@EnableScheduling  // 启用定时任务
public class JiguangInfoApplication {

    public static void main(String[] args) {
        SpringApplication.run(JiguangInfoApplication.class, args);
        System.out.println("============================================");
        System.out.println("       极光密码后端服务启动成功!");
        System.out.println("============================================");
    }
}