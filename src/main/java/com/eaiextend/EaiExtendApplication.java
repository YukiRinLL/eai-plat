package com.eaiextend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * EAI Extend 启动类
 * 
 * 企业应用集成扩展模块，提供：
 * - API 网关（统一入口、认证、加密、签名）
 * - JWT 认证
 * - 数据加密（AES256）
 * - 消息队列（MQ）
 * - SFTP 文件传输
 */
@SpringBootApplication(scanBasePackages = "com.eaiextend")
public class EaiExtendApplication {
    
    public static void main(String[] args) {
        System.setProperty("spring.profiles.active", "extend");
        SpringApplication.run(EaiExtendApplication.class, args);
    }
}