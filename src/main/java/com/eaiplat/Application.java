package com.eaiplat;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * eai-plat 启动类
 * 
 * 基于 eai-plat 核心机制构建的最小版本实验项目，包含：
 * - Rhino JavaScript 引擎集成
 * - XML 配置驱动的服务注册机制
 * - ProcessContext 流程上下文（ThreadLocal 线程隔离）
 * - 数据源管理（H2 内存数据库）
 * - HTTP 客户端
 */
@SpringBootApplication
public class Application {
    
    /**
     * Spring Boot 启动入口
     */
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}