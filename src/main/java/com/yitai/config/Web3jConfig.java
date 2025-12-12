package com.yitai.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.http.HttpService;

/**
 * Web3j配置类
 * 用于配置和初始化Web3j实例
 * 
 * 该配置类负责创建和配置Web3j Bean，Web3j是一个轻量级、高度模块化、反应式、类型安全的Java和Android库，
 * 用于处理智能合约并与以太坊网络上的客户端（节点）集成。
 * 
 * 主要功能：
 * 1. 创建Web3j实例并连接到以太坊节点
 * 2. 配置HTTP服务参数
 * 3. 将Web3j实例注册为Spring Bean供其他组件使用
 * 
 * 注意事项：
 * 1. 当前使用的是Infura提供的公共节点，生产环境中建议使用自己的节点或付费服务
 * 2. API密钥已硬编码在代码中，生产环境中应从配置文件或环境变量中读取
 */
@Configuration
public class Web3jConfig {

    /**
     * 创建并配置Web3j Bean
     * 
     * 该方法创建一个Web3j实例并将其注册为Spring Bean，使得其他组件可以通过@Autowired注解注入使用。
     * 
     * 配置详情：
     * 1. 使用HttpService连接到Infura的以太坊主网节点
     * 2. Infura是一个流行的以太坊节点提供商，提供稳定可靠的节点服务
     * 3. 当前使用的是演示用的API密钥，生产环境中应替换为自己的密钥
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