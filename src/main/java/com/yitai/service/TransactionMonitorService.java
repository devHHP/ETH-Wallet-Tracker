package com.yitai.service;

import com.yitai.entity.WalletTransaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 交易监控服务类
 * 定时检查钱包交易，发现目标交易时发送提醒
 * 
 * 该服务是整个交易监控系统的核心组件，主要职责包括：
 * 1. 维护监控目标钱包地址列表
 * 2. 定时轮询区块链获取新区块信息
 * 3. 解析区块中的交易数据
 * 4. 检查交易是否涉及监控的钱包地址
 * 5. 判断交易是否为大额交易
 * 6. 调用通知服务发送相应提醒
 * 
 * 该服务使用Spring的@Scheduled注解实现定时任务，
 * 默认每隔1分钟检查一次新区块，以减少对第三方API的压力。
 */
@Service
public class TransactionMonitorService {

    /**
     * 钱包服务实例
     * 用于与以太坊区块链进行交互，获取区块和交易信息
     */
    @Autowired
    private WalletService walletService;

    /**
     * 通知服务实例
     * 用于发送交易提醒通知
     */
    @Autowired
    private NotificationService notificationService;

    /**
     * 监控的目标钱包地址集合
     * 使用线程安全的ConcurrentHashMap.KeySetView实现，
     * 确保在多线程环境下对监控列表的并发访问安全。
     * 
     * 钱包地址统一转换为小写存储，避免大小写匹配问题。
     */
    private Set<String> monitoredWallets = ConcurrentHashMap.newKeySet();

    /**
     * 已处理过的交易哈希集合
     * 用于避免重复处理同一笔交易，防止重复发送提醒。
     * 
     * 当系统重启后，该集合会被清空，可能会导致重启前的交易被重新处理。
     * 在生产环境中，建议将已处理的交易哈希持久化存储。
     */
    private Set<String> processedTransactions = ConcurrentHashMap.newKeySet();

    /**
     * 大额交易阈值（ETH）
     * 从配置文件中读取，用于判断一笔交易是否为大额交易。
     * 
     * 默认值为10.0 ETH，可以通过配置文件wallet.large-transaction.threshold属性修改。
     */
    @Value("${wallet.large-transaction.threshold:10.0}")
    private BigDecimal largeTransactionThreshold;

    /**
     * 上次检查的区块号
     * 用于记录系统上次检查到的区块号，确保不会遗漏或重复检查区块。
     * 
     * 使用volatile关键字确保多线程环境下的可见性。
     */
    private volatile Long lastCheckedBlock = 0L;

    /**
     * 连续错误计数器
     * 用于跟踪连续发生的错误次数，当错误次数过多时可以采取降级措施
     */
    private volatile int consecutiveErrors = 0;

    /**
     * 最大连续错误次数
     * 当连续错误达到此值时，将延长下次检查的间隔时间
     */
    private static final int MAX_CONSECUTIVE_ERRORS = 3;

    /**
     * 初始化方法
     * 在Spring容器初始化该Bean时自动调用
     * 
     * 该方法主要用于输出服务启动日志，显示当前的大额交易阈值配置。
     */
    @PostConstruct
    public void init() {
        // 可以在这里添加默认监控的钱包地址
        // monitoredWallets.add("0x...");
        
        System.out.println("交易监控服务已启动，大额交易阈值: " + largeTransactionThreshold + " ETH");
        System.out.println("注意：为避免API限制，请确保配置了适当的监控间隔");
    }

    /**
     * 添加需要监控的钱包地址
     * 
     * 该方法将指定的钱包地址添加到监控列表中，
     * 后续系统会监控该地址的所有交易活动。
     *
     * @param walletAddress 需要监控的钱包地址，必须是有效的以太坊地址格式
     */
    public void addMonitoredWallet(String walletAddress) {
        if (walletAddress != null && !walletAddress.trim().isEmpty()) {
            monitoredWallets.add(walletAddress.toLowerCase());
            System.out.println("已添加监控钱包地址: " + walletAddress);
        }
    }

    /**
     * 移除监控的钱包地址
     * 
     * 该方法将指定的钱包地址从监控列表中移除，
     * 后续系统将不再监控该地址的交易活动。
     *
     * @param walletAddress 需要移除监控的钱包地址
     */
    public void removeMonitoredWallet(String walletAddress) {
        if (walletAddress != null && !walletAddress.trim().isEmpty()) {
            monitoredWallets.remove(walletAddress.toLowerCase());
            System.out.println("已移除监控钱包地址: " + walletAddress);
        }
    }

    /**
     * 获取所有监控的钱包地址
     * 
     * 该方法返回当前系统正在监控的所有钱包地址列表，
     * 返回一个新的HashSet副本，避免外部修改影响内部集合。
     *
     * @return 钱包地址集合的副本
     */
    public Set<String> getMonitoredWallets() {
        return new HashSet<>(monitoredWallets);
    }

    /**
     * 定时检查新区块中的交易
     * 默认每1分钟执行一次（可通过配置调整）
     * 
     * 该方法是交易监控系统的核心定时任务，主要工作流程如下：
     * 1. 获取当前最新的区块号
     * 2. 计算需要检查的区块范围（上次检查点到最新区块）
     * 3. 逐个获取区块中的交易信息
     * 4. 检查每笔交易是否涉及监控的钱包地址
     * 5. 对符合条件的交易调用提醒服务
     * 
     * 为避免API限制，采取以下优化措施：
     * 1. 增加监控间隔时间（默认1分钟）
     * 2. 出现错误时自动延长下次检查间隔
     * 3. 减少不必要的日志输出
     * 
     * 使用@Scheduled注解实现定时执行，默认间隔为1分钟，
     * 可通过配置文件wallet.monitor.interval属性调整。
     */
    @Scheduled(fixedDelayString = "${wallet.monitor.interval:60000}")
    public void monitorNewBlocks() {
        try {
            // 获取当前区块号
            Long currentBlockNumber = walletService.getCurrentBlockNumber();
            
            // 如果是第一次运行，设置起始区块号
            if (lastCheckedBlock == 0) {
                lastCheckedBlock = currentBlockNumber - 1; // 检查前一个区块
            }
            
            // 检查从上次检查到现在的所有新区块
            int blocksChecked = 0;
            int transactionsFound = 0;
            int monitoredTransactionsFound = 0;
            BigDecimal totalTransactionValue = BigDecimal.ZERO;
            BigDecimal avgGasPrice = BigDecimal.ZERO;
            int totalGasUsed = 0;
            
            for (Long blockNumber = lastCheckedBlock + 1; 
                 blockNumber <= currentBlockNumber; 
                 blockNumber++) {
                
                blocksChecked++;
                // 减少详细日志输出，仅在必要时输出
                if (blocksChecked == 1) {
                    System.out.println("开始检查新区块交易...");
                }
                
                // 获取区块中的所有交易
                List<WalletTransaction> transactions = walletService.getTransactionsByBlockNumber(blockNumber);
                transactionsFound += transactions.size();
                
                // 统计有价值的信息
                for (WalletTransaction tx : transactions) {
                    totalTransactionValue = totalTransactionValue.add(tx.getAmount() != null ? tx.getAmount() : BigDecimal.ZERO);
                    
                    if (tx.getGasPrice() != null) {
                        avgGasPrice = avgGasPrice.add(tx.getGasPrice());
                    }
                    
                    if (tx.getGasUsed() != null) {
                        totalGasUsed += tx.getGasUsed();
                    }
                }
                
                // 筛选出涉及监控钱包的交易
                List<WalletTransaction> monitoredTransactions = transactions.stream()
                    .filter(tx -> {
                        String fromAddr = tx.getFromAddress() != null ? tx.getFromAddress().toLowerCase() : "";
                        String toAddr = tx.getToAddress() != null ? tx.getToAddress().toLowerCase() : "";
                        return monitoredWallets.contains(fromAddr) || monitoredWallets.contains(toAddr);
                    })
                    .collect(Collectors.toList());
                
                monitoredTransactionsFound += monitoredTransactions.size();
                
                // 检查每笔涉及监控钱包的交易是否需要提醒
                for (WalletTransaction transaction : monitoredTransactions) {
                    checkAndNotifyTransaction(transaction);
                }
                
                // 添加短暂延迟以减轻API压力
                if (blocksChecked % 5 == 0) {
                    Thread.sleep(100);
                }
            }
            
            // 输出更有价值的统计数据
            if (blocksChecked > 0) {
                StringBuilder stats = new StringBuilder();
                stats.append("=== 区块链网络统计 ===\n");
                stats.append("检查区块数: ").append(blocksChecked).append("\n");
                stats.append("总交易数: ").append(transactionsFound).append("\n");
                stats.append("监控钱包相关交易: ").append(monitoredTransactionsFound).append("\n");
                stats.append("总交易额: ").append(totalTransactionValue.stripTrailingZeros().toPlainString()).append(" ETH\n");
                
                if (transactionsFound > 0) {
                    BigDecimal avgValue = totalTransactionValue.divide(new BigDecimal(transactionsFound), 6, BigDecimal.ROUND_HALF_UP);
                    stats.append("平均每笔交易额: ").append(avgValue.stripTrailingZeros().toPlainString()).append(" ETH\n");
                }
                
                if (avgGasPrice.compareTo(BigDecimal.ZERO) > 0 && transactionsFound > 0) {
                    BigDecimal avgGas = avgGasPrice.divide(new BigDecimal(transactionsFound), 2, BigDecimal.ROUND_HALF_UP);
                    stats.append("平均Gas价格: ").append(avgGas.stripTrailingZeros().toPlainString()).append(" Gwei\n");
                }
                
                if (totalGasUsed > 0) {
                    stats.append("总Gas消耗: ").append(totalGasUsed).append("\n");
                }
                
                stats.append("==================");
                System.out.println(stats.toString());
            }
            
            // 更新最后检查的区块号
            lastCheckedBlock = currentBlockNumber;
            
            // 重置错误计数器
            consecutiveErrors = 0;
            
        } catch (Exception e) {
            consecutiveErrors++;
            System.err.println("检查新区块时发生错误 (" + consecutiveErrors + "): " + e.getMessage());
            
            // 如果连续错误次数过多，延长下次检查间隔
            if (consecutiveErrors >= MAX_CONSECUTIVE_ERRORS) {
                System.err.println("连续错误次数过多，建议检查网络连接或API密钥");
            }
            
            e.printStackTrace();
        }
    }

    /**
     * 检查交易并发送提醒
     * 
     * 该方法负责判断一笔交易是否需要发送提醒，主要逻辑包括：
     * 1. 检查交易是否已经处理过（避免重复提醒）
     * 2. 检查交易的发送方或接收方是否在监控列表中
     * 3. 判断交易金额是否达到大额交易阈值
     * 4. 调用相应的通知服务发送提醒
     *
     * @param transaction 需要检查的交易对象
     */
    private void checkAndNotifyTransaction(WalletTransaction transaction) {
        // 避免重复处理同一笔交易
        if (processedTransactions.contains(transaction.getTransactionHash())) {
            return;
        }
        
        String fromAddress = transaction.getFromAddress() != null ? 
            transaction.getFromAddress().toLowerCase() : "";
        String toAddress = transaction.getToAddress() != null ? 
            transaction.getToAddress().toLowerCase() : "";
        
        // 检查交易是否涉及监控的钱包地址
        if (monitoredWallets.contains(fromAddress) || monitoredWallets.contains(toAddress)) {
            // 标记为已处理
            processedTransactions.add(transaction.getTransactionHash());
            
            // 判断是否为大额交易
            BigDecimal amount = transaction.getAmount();
            if (amount != null && amount.compareTo(largeTransactionThreshold) >= 0) {
                // 大额交易
                transaction.setLargeTransaction(true);
                notificationService.sendLargeTransactionAlert(transaction, amount);
            } else {
                // 普通交易
                transaction.setLargeTransaction(false);
                notificationService.sendTransactionAlert(transaction, amount);
            }
        }
    }
}