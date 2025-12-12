package com.yitai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Spring Boot 主应用类
 * ETH钱包追踪器Web应用程序入口点
 * 
 * 该类是整个应用程序的启动入口，负责初始化Spring Boot应用环境。
 * 
 * 主要功能包括：
 * 1. 启动Spring Boot应用程序
 * 2. 启用定时任务调度功能（用于交易监控）
 * 3. 自动扫描和加载组件（Controller、Service、Repository等）
 * 4. 加载配置文件并应用相关配置
 * 
 * 应用启动后将提供以下服务：
 * - 钱包余额查询API
 * - 区块链区块号查询API
 * - 钱包交易监控和提醒服务
 */
@SpringBootApplication
@EnableScheduling
public class EthWalletTrackerApplication {

    /**
     * Spring Boot 应用程序主方法
     * 
     * 该方法是Java应用程序的入口点，负责启动Spring Boot应用。
     * SpringApplication.run()方法会执行以下操作：
     * 1. 创建应用程序上下文
     * 2. 扫描并注册组件
     * 3. 启动内嵌Web服务器（默认Tomcat）
     * 4. 初始化各种配置和服务
     * 
     * @param args 命令行参数，可用于传递启动配置
     */
    public static void main(String[] args) {
        SpringApplication.run(EthWalletTrackerApplication.class, args);
    }
}