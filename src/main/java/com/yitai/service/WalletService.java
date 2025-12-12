package com.yitai.service;

import com.yitai.entity.WalletTransaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.methods.response.EthBlockNumber;
import org.web3j.protocol.core.methods.response.EthGetBalance;
import org.web3j.protocol.core.methods.response.EthBlock;
import org.web3j.protocol.core.methods.response.EthGetTransactionReceipt;

import javax.annotation.PreDestroy;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * 钱包服务类
 * 提供与以太坊区块链交互的核心业务逻辑
 * 
 * 该服务是系统与以太坊区块链通信的核心组件，封装了所有与区块链交互的操作，
 * 包括查询区块信息、获取钱包余额、解析交易数据等功能。
 * 
 * 主要特性：
 * 1. 使用Web3j库与以太坊节点通信
 * 2. 提供多种查询功能（余额、区块号、交易等）
 * 3. 处理单位转换（Wei到ETH）
 * 4. 验证以太坊地址格式有效性
 * 5. 管理Web3j连接的生命周期
 */
@Service
public class WalletService {

    // Web3j实例，用于与以太坊网络交互的核心对象
    /**
     * Web3j实例，用于与以太坊网络交互的核心对象
     * 通过Spring的@Autowired注解自动注入，在整个服务生命周期内复用
     */
    @Autowired
    private Web3j web3j;

    /**
     * 销毁Web3j实例
     * 在Spring容器销毁该Bean时自动调用
     * 
     * 该方法确保在应用关闭时正确释放Web3j资源，
     * 避免连接泄露等问题。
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
     * 该方法支持一次性查询多个钱包地址的余额，通过在查询之间添加短暂延时
     * 来避免对以太坊节点造成过大压力，防止触发频率限制。
     * 
     * @param addresses 钱包地址列表，每个地址都必须是有效的以太坊地址格式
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
     * 获取指定区块的交易信息
     * 
     * 该方法通过区块号获取对应区块的完整信息，并从中提取所有交易数据，
     * 将原始的Web3j交易对象转换为系统内部使用的WalletTransaction对象。
     * 
     * 实现细节：
     * 1. 调用ethGetBlockByNumber方法获取区块信息
     * 2. 遍历区块中的所有交易
     * 3. 将Web3j的Transaction对象转换为WalletTransaction对象
     * 4. 处理交易时间戳转换（Unix时间戳转LocalDateTime）
     * 5. 处理金额单位转换（Wei转ETH）
     * 6. 获取交易的Gas信息和状态
     * 
     * @param blockNumber 区块号，必须是有效的区块编号
     * @return 区块中的交易列表，每个元素都是WalletTransaction对象
     * @throws Exception 网络异常、区块不存在或其他错误
     */
    public List<WalletTransaction> getTransactionsByBlockNumber(Long blockNumber) throws Exception {
        List<WalletTransaction> transactions = new ArrayList<>();
        
        // 获取区块信息
        EthBlock block = web3j.ethGetBlockByNumber(
            org.web3j.protocol.core.DefaultBlockParameter.valueOf(BigInteger.valueOf(blockNumber)), 
            true).send();
        
        // 解析区块中的交易
        if (block.getBlock() != null && block.getBlock().getTransactions() != null) {
            for (EthBlock.TransactionResult<?> transactionResult : block.getBlock().getTransactions()) {
                if (transactionResult.get() instanceof org.web3j.protocol.core.methods.response.Transaction) {
                    org.web3j.protocol.core.methods.response.Transaction tx = 
                        (org.web3j.protocol.core.methods.response.Transaction) transactionResult.get();
                    
                    // 转换为WalletTransaction对象
                    WalletTransaction walletTx = new WalletTransaction();
                    walletTx.setTransactionHash(tx.getHash());
                    walletTx.setFromAddress(tx.getFrom());
                    walletTx.setToAddress(tx.getTo());
                    walletTx.setAmount(convertWeiToEth(tx.getValue()));
                    // 使用区块时间戳代替交易时间戳，因为交易对象中可能没有时间戳字段
                    walletTx.setTimestamp(LocalDateTime.ofInstant(
                        Instant.ofEpochSecond(block.getBlock().getTimestamp().longValue()), 
                        ZoneOffset.UTC));
                    walletTx.setBlockNumber(blockNumber);
                    
                    // 设置Gas相关信息
                    if (tx.getGasPrice() != null) {
                        // 将Wei转换为Gwei (1 Gwei = 10^9 Wei)
                        walletTx.setGasPrice(new BigDecimal(tx.getGasPrice()).divide(BigDecimal.TEN.pow(9)));
                    }
                    
                    if (tx.getGas() != null) {
                        walletTx.setGasUsed(tx.getGas().longValue());
                    }
                    
                    // 获取交易状态
                    try {
                        EthGetTransactionReceipt receipt = web3j.ethGetTransactionReceipt(tx.getHash()).send();
                        if (receipt.getTransactionReceipt().isPresent()) {
                            walletTx.setStatus(receipt.getTransactionReceipt().get().getStatus().equals("0x1"));
                        }
                    } catch (Exception e) {
                        // 如果无法获取交易回执，将状态设为null
                        walletTx.setStatus(null);
                    }
                    
                    transactions.add(walletTx);
                }
            }
        }
        
        return transactions;
    }
    
    /**
     * 将Wei单位转换为ETH单位
     * 
     * 以太坊中金额的最小单位是Wei，1 ETH = 10^18 Wei。
     * 该方法负责将Wei单位的BigInteger值转换为ETH单位的BigDecimal值。
     * 
     * @param valueInWei Wei单位的值，使用BigInteger存储大整数
     * @return ETH单位的值，使用BigDecimal确保精度
     */
    private BigDecimal convertWeiToEth(BigInteger valueInWei) {
        if (valueInWei == null) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(valueInWei).divide(BigDecimal.TEN.pow(18));
    }

    /**
     * 验证以太坊地址格式是否有效
     * 
     * 该方法检查给定的字符串是否符合以太坊地址的格式要求：
     * 1. 不为空
     * 2. 以"0x"开头
     * 3. 总长度为42个字符
     * 4. 除了"0x"前缀外，其余字符都是有效的十六进制字符（0-9, a-f, A-F）
     * 
     * @param address 待验证的地址字符串
     * @return 地址是否有效，true表示有效，false表示无效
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