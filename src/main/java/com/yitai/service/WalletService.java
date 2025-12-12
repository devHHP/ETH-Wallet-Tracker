package com.yitai.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.methods.response.EthBlockNumber;
import org.web3j.protocol.core.methods.response.EthGetBalance;

import javax.annotation.PreDestroy;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 钱包服务类
 * 提供与以太坊区块链交互的核心业务逻辑
 */
@Service
public class WalletService {

    // Web3j实例，用于与以太坊网络交互的核心对象
    /**
     * 初始化Web3j实例
     * 在Spring容器初始化该Bean时自动调用
     */
    @Autowired
    private Web3j web3j;

    /**
     * 销毁Web3j实例
     * 在Spring容器销毁该Bean时自动调用
     */
    @PreDestroy
    public void destroy() {
        if (web3j != null) {
            web3j.shutdown();
        }
    }

    /**
     * 获取当前区块号
     * 
     * 区块链概念说明：
     * 1. 区块(Block) - 区块链中包含一组交易记录的数据结构
     * 2. 区块号(Block Number) - 区块在区块链中的位置索引
     * 3. 最新区块号反映了区块链网络的实时状态
     * 
     * Web3j技术细节：
     * 1. ethBlockNumber() - 调用以太坊JSON-RPC的eth_blockNumber方法
     * 2. send() - 同步发送请求并等待响应
     * 
     * @return 当前区块号
     * @throws Exception 网络异常或其他错误
     */
    public Long getCurrentBlockNumber() throws Exception {
        // 发送eth_blockNumber请求获取当前区块号
        EthBlockNumber blockNumber = web3j.ethBlockNumber().send();
        return blockNumber.getBlockNumber().longValue();
    }

    /**
     * 查询指定地址的ETH余额
     * 
     * 加密货币概念说明：
     * 1. ETH - 以太坊网络的原生加密货币
     * 2. Wei - ETH的最小单位，1 ETH = 10^18 Wei
     * 3. 钱包地址 - 以太坊账户的唯一标识符，以"0x"开头的42位十六进制字符串
     * 
     * Web3j技术细节：
     * 1. ethGetBalance() - 调用以太坊JSON-RPC的eth_getBalance方法
     * 2. DefaultBlockParameterName.LATEST - 查询最新区块状态下的余额
     * 3. BigInteger - 用于处理大整数的Wei值
     * 4. BigDecimal - 用于精确的数值计算和单位转换
     * 
     * @param address 钱包地址，必须是以"0x"开头的42位十六进制字符串
     * @return 以ETH为单位的余额
     * @throws Exception 网络异常、地址无效或其他错误
     */
    public BigDecimal getEthBalance(String address) throws Exception {
        // 发送eth_getBalance请求获取指定地址的ETH余额(以Wei为单位)
        EthGetBalance balance = web3j.ethGetBalance(address, org.web3j.protocol.core.DefaultBlockParameterName.LATEST).send();
        // 获取以Wei为单位的余额值
        BigInteger balanceInWei = balance.getBalance();

        // 将Wei转换为ETH单位(1 ETH = 10^18 Wei)
        // 使用BigDecimal确保精度，避免浮点数运算误差
        return new BigDecimal(balanceInWei).divide(BigDecimal.TEN.pow(18));
    }

    /**
     * 批量查询多个地址的ETH余额
     * 
     * @param addresses 钱包地址列表
     * @return 包含地址和对应余额的映射列表
     * @throws Exception 网络异常或其他错误
     */
    public List<Map<String, Object>> getEthBalances(List<String> addresses) throws Exception {
        List<Map<String, Object>> balances = new ArrayList<>();

        for (String address : addresses) {
            BigDecimal balance = getEthBalance(address);

            Map<String, Object> balanceInfo = new HashMap<>();
            balanceInfo.put("address", address);
            balanceInfo.put("balance", balance);
            balanceInfo.put("unit", "ETH");

            balances.add(balanceInfo);

            // 添加短暂延时避免请求过于频繁
            Thread.sleep(200);
        }

        return balances;
    }

    /**
     * 验证以太坊地址格式是否有效
     * 
     * @param address 待验证的地址
     * @return 地址是否有效
     */
    public boolean isValidEthereumAddress(String address) {
        // 检查地址是否为空
        if (address == null || address.isEmpty()) {
            return false;
        }

        // 检查地址是否以0x开头且长度为42位
        if (!address.startsWith("0x") || address.length() != 42) {
            return false;
        }

        // 检查除了0x前缀外的字符是否都是有效的十六进制字符
        String hexPart = address.substring(2);
        return hexPart.matches("[0-9a-fA-F]+");
    }
}