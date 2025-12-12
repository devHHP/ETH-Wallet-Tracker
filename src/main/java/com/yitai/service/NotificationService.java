package com.yitai.service;

import com.yitai.entity.WalletTransaction;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 通知服务类
 * 用于发送交易提醒通知
 * 
 * 该服务负责处理交易监控系统检测到的交易事件，
 * 并根据交易类型（普通交易或大额交易）发送相应的提醒通知。
 * 
 * 当前实现将通知输出到控制台，实际应用中可以扩展为：
 * - 邮件通知
 * - 短信通知
 * - 第三方推送服务（如微信、钉钉等）
 * - 专门的监控平台告警
 */
@Service
public class NotificationService {

    /**
     * 发送普通交易提醒
     * 当监控到目标钱包发生普通交易时调用此方法
     * 
     * 该方法会输出交易的基本信息到控制台，包括：
     * - 交易哈希值
     * - 发送方地址
     * - 接收方地址
     * - 交易金额
     * - 区块号
     * - 交易时间
     * - Gas相关信息
     *
     * @param transaction 检测到的交易信息对象，包含交易的详细数据
     * @param amount 交易金额(ETH)，使用BigDecimal确保精度
     */
    public void sendTransactionAlert(WalletTransaction transaction, BigDecimal amount) {
        // 减少System.out.println的使用，合并为较少的输出语句
        StringBuilder sb = new StringBuilder();
        sb.append("=== 钱包交易提醒 ===\n");
        sb.append("检测到钱包交易:\n");
        sb.append("  交易哈希: ").append(transaction.getTransactionHash()).append("\n");
        sb.append("  发送方: ").append(transaction.getFromAddress()).append("\n");
        sb.append("  接收方: ").append(transaction.getToAddress()).append("\n");
        sb.append("  金额: ").append(amount.stripTrailingZeros().toPlainString()).append(" ETH\n");
        sb.append("  区块号: ").append(transaction.getBlockNumber()).append("\n");
        sb.append("  时间: ").append(transaction.getTimestamp()).append("\n");
        
        // 添加Gas信息
        if (transaction.getGasPrice() != null) {
            sb.append("  Gas价格: ").append(transaction.getGasPrice().stripTrailingZeros().toPlainString()).append(" Gwei\n");
        }
        
        if (transaction.getGasUsed() != null) {
            sb.append("  Gas用量: ").append(transaction.getGasUsed()).append("\n");
        }
        
        if (transaction.getStatus() != null) {
            sb.append("  状态: ").append(transaction.getStatus() ? "成功" : "失败").append("\n");
        }
        
        sb.append("==================");
        
        System.out.println(sb.toString());
        
        // TODO: 实现真实的提醒逻辑，比如:
        // 1. 发送邮件通知
        // 2. 发送短信通知
        // 3. 调用第三方推送服务
        // 4. 发送到专门的监控平台
    }

    /**
     * 发送大额交易提醒
     * 当监控到目标钱包发生大额交易时调用此方法
     * 
     * 该方法会输出大额交易的详细信息到控制台，并使用特殊标识引起注意。
     * 大额交易的判断依据是在配置文件中设置的阈值（默认10 ETH）。
     * 
     * 输出的信息包括：
     * - 交易哈希值
     * - 发送方地址
     * - 接收方地址
     * - 交易金额
     * - 区块号
     * - 交易时间
     * - Gas相关信息

     * @param transaction 检测到的大额交易信息对象，包含交易的详细数据
     * @param amount 交易金额(ETH)，使用BigDecimal确保精度
     */
    public void sendLargeTransactionAlert(WalletTransaction transaction, BigDecimal amount) {
        // 减少System.out.println的使用，合并为较少的输出语句
        StringBuilder sb = new StringBuilder();
        sb.append("=== 【大额交易提醒】 ===\n");
        sb.append("检测到大额钱包交易:\n");
        sb.append("  交易哈希: ").append(transaction.getTransactionHash()).append("\n");
        sb.append("  发送方: ").append(transaction.getFromAddress()).append("\n");
        sb.append("  接收方: ").append(transaction.getToAddress()).append("\n");
        sb.append("  金额: ").append(amount.stripTrailingZeros().toPlainString()).append(" ETH\n");
        sb.append("  区块号: ").append(transaction.getBlockNumber()).append("\n");
        sb.append("  时间: ").append(transaction.getTimestamp()).append("\n");
        
        // 添加Gas信息
        if (transaction.getGasPrice() != null) {
            sb.append("  Gas价格: ").append(transaction.getGasPrice().stripTrailingZeros().toPlainString()).append(" Gwei\n");
        }
        
        if (transaction.getGasUsed() != null) {
            sb.append("  Gas用量: ").append(transaction.getGasUsed()).append("\n");
        }
        
        if (transaction.getStatus() != null) {
            sb.append("  状态: ").append(transaction.getStatus() ? "成功" : "失败").append("\n");
        }
        
        sb.append("=====================");
        
        System.out.println(sb.toString());
        
        // TODO: 实现真实的大额交易提醒逻辑，比如:
        // 1. 发送紧急邮件通知
        // 2. 发送短信通知
        // 3. 调用电话通知服务
        // 4. 发送到专门的监控平台
    }
}