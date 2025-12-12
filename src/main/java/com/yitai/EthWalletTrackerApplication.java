package com.yitai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot 主应用类
 * ETH钱包追踪器Web应用程序入口点
 */
@SpringBootApplication
public class EthWalletTrackerApplication {

    /**
     * Spring Boot 应用程序主方法
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(EthWalletTrackerApplication.class, args);
    }
}