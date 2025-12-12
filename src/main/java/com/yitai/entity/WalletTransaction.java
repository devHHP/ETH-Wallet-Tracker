package com.yitai.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 钱包交易实体类
 * 用于存储和跟踪以太坊区块链上的钱包交易记录
 * 
 * 该类封装了一笔以太坊交易的核心信息，包括：
 * - 交易唯一标识（哈希值）
 * - 交易参与方（发送方和接收方地址）
 * - 交易金额（以ETH为单位）
 * - 交易时间戳
 * - 所属区块号
 * - 是否为大额交易标记
 * - Gas价格和Gas使用量（用于分析交易成本）
 * - 交易状态（成功/失败）
 */
public class WalletTransaction {
    /**
     * 交易哈希值
     * 以太坊中每笔交易的唯一标识符，用于区分不同的交易
     */
    private String transactionHash;
    
    /**
     * 发送方地址
     * 发起交易的钱包地址，格式为0x开头的42位十六进制字符串
     */
    private String fromAddress;
    
    /**
     * 接收方地址
     * 接收交易的钱包地址，格式为0x开头的42位十六进制字符串
     * 对于合约创建交易，该字段可能为null
     */
    private String toAddress;
    
    /**
     * 交易金额
     * 以ETH为单位的交易金额，使用BigDecimal确保精度
     */
    private BigDecimal amount;
    
    /**
     * 交易时间戳
     * 交易被打包进区块的时间，使用LocalDateTime类型存储
     */
    private LocalDateTime timestamp;
    
    /**
     * 是否为大额交易标记
     * 用于标识该交易是否超过预设的大额交易阈值
     * true表示大额交易，false表示普通交易
     */
    private Boolean isLargeTransaction;
    
    /**
     * 区块号
     * 该交易被打包进的区块编号
     */
    private Long blockNumber;
    
    /**
     * Gas价格
     * 交易中用户愿意支付的Gas单价（Gwei单位）
     * 反映了网络拥堵程度和用户对交易速度的要求
     */
    private BigDecimal gasPrice;
    
    /**
     * Gas使用量
     * 交易实际消耗的Gas数量
     * 反映了交易的复杂程度
     */
    private Long gasUsed;
    
    /**
     * 交易状态
     * true表示交易成功，false表示交易失败
     */
    private Boolean status;

    /**
     * 无参构造函数
     * 用于创建空的WalletTransaction对象实例
     */
    public WalletTransaction() {}

    /**
     * 带参构造函数
     * 用于创建包含基本信息的WalletTransaction对象实例
     * 
     * @param transactionHash 交易哈希值
     * @param fromAddress 发送方地址
     * @param toAddress 接收方地址
     * @param amount 交易金额（ETH单位）
     * @param timestamp 交易时间戳
     * @param blockNumber 区块号
     */
    public WalletTransaction(String transactionHash, String fromAddress, String toAddress, 
                           BigDecimal amount, LocalDateTime timestamp, Long blockNumber) {
        this.transactionHash = transactionHash;
        this.fromAddress = fromAddress;
        this.toAddress = toAddress;
        this.amount = amount;
        this.timestamp = timestamp;
        this.blockNumber = blockNumber;
        this.isLargeTransaction = false; // 默认不是大额交易
    }

    // Getters and Setters
    
    /**
     * 获取交易哈希值
     * 
     * @return 交易哈希值字符串
     */
    public String getTransactionHash() {
        return transactionHash;
    }

    /**
     * 设置交易哈希值
     * 
     * @param transactionHash 交易哈希值
     */
    public void setTransactionHash(String transactionHash) {
        this.transactionHash = transactionHash;
    }

    /**
     * 获取发送方地址
     * 
     * @return 发送方钱包地址
     */
    public String getFromAddress() {
        return fromAddress;
    }

    /**
     * 设置发送方地址
     * 
     * @param fromAddress 发送方钱包地址
     */
    public void setFromAddress(String fromAddress) {
        this.fromAddress = fromAddress;
    }

    /**
     * 获取接收方地址
     * 
     * @return 接收方钱包地址
     */
    public String getToAddress() {
        return toAddress;
    }

    /**
     * 设置接收方地址
     * 
     * @param toAddress 接收方钱包地址
     */
    public void setToAddress(String toAddress) {
        this.toAddress = toAddress;
    }

    /**
     * 获取交易金额
     * 
     * @return 以ETH为单位的交易金额
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * 设置交易金额
     * 
     * @param amount 以ETH为单位的交易金额
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * 获取交易时间戳
     * 
     * @return 交易时间戳
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /**
     * 设置交易时间戳
     * 
     * @param timestamp 交易时间戳
     */
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * 获取是否为大额交易标记
     * 
     * @return true表示大额交易，false表示普通交易
     */
    public Boolean getLargeTransaction() {
        return isLargeTransaction;
    }

    /**
     * 设置是否为大额交易标记
     * 
     * @param largeTransaction true表示大额交易，false表示普通交易
     */
    public void setLargeTransaction(Boolean largeTransaction) {
        isLargeTransaction = largeTransaction;
    }

    /**
     * 获取区块号
     * 
     * @return 区块编号
     */
    public Long getBlockNumber() {
        return blockNumber;
    }

    /**
     * 设置区块号
     * 
     * @param blockNumber 区块编号
     */
    public void setBlockNumber(Long blockNumber) {
        this.blockNumber = blockNumber;
    }
    
    /**
     * 获取Gas价格
     * 
     * @return Gas价格（Gwei单位）
     */
    public BigDecimal getGasPrice() {
        return gasPrice;
    }
    
    /**
     * 设置Gas价格
     * 
     * @param gasPrice Gas价格（Gwei单位）
     */
    public void setGasPrice(BigDecimal gasPrice) {
        this.gasPrice = gasPrice;
    }
    
    /**
     * 获取Gas使用量
     * 
     * @return Gas使用量
     */
    public Long getGasUsed() {
        return gasUsed;
    }
    
    /**
     * 设置Gas使用量
     * 
     * @param gasUsed Gas使用量
     */
    public void setGasUsed(Long gasUsed) {
        this.gasUsed = gasUsed;
    }
    
    /**
     * 获取交易状态
     * 
     * @return 交易状态（true表示成功，false表示失败）
     */
    public Boolean getStatus() {
        return status;
    }
    
    /**
     * 设置交易状态
     * 
     * @param status 交易状态（true表示成功，false表示失败）
     */
    public void setStatus(Boolean status) {
        this.status = status;
    }

    /**
     * 重写toString方法
     * 用于输出WalletTransaction对象的详细信息，便于调试和日志记录
     * 
     * @return 包含所有字段信息的字符串表示
     */
    @Override
    public String toString() {
        return "WalletTransaction{" +
                "transactionHash='" + transactionHash + '\'' +
                ", fromAddress='" + fromAddress + '\'' +
                ", toAddress='" + toAddress + '\'' +
                ", amount=" + amount +
                ", timestamp=" + timestamp +
                ", isLargeTransaction=" + isLargeTransaction +
                ", blockNumber=" + blockNumber +
                ", gasPrice=" + gasPrice +
                ", gasUsed=" + gasUsed +
                ", status=" + status +
                '}';
    }
}