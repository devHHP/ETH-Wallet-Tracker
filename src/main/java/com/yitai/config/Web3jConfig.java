package com.yitai.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.http.HttpService;

/**
 * Web3j配置类
 * 用于配置和初始化Web3j实例
 */
@Configuration
public class Web3jConfig {

    /**
     * 创建并配置Web3j Bean
     * 
     * @return 配置好的Web3j实例
     */
    @Bean
    public Web3j web3j() {
        // 使用Alchemy的公共节点作为示例
        // 在生产环境中，建议使用自己的API密钥
        //39694130df2f4861ad554c329a056644
        return Web3j.build(new HttpService("https://mainnet.infura.io/v3/39694130df2f4861ad554c329a056644"));
    }
}