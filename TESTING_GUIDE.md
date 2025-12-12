# 项目测试指南

本指南将帮助您全面测试ETH钱包追踪器项目的各项功能，确保系统正常运行。

## 测试环境准备

### 必需软件
1. Postman（API测试工具）或curl命令行工具
2. 浏览器（Chrome、Firefox等）
3. 正常运行的ETH钱包追踪器应用

### 测试数据准备
准备一些测试用的ETH钱包地址：
- 0x742d35Cc6634C0532925a3b8D91D0a74b4A3Bb31
- 0xbe0eb53f46cd790cd13851d5eff43d12404d33e8
- 0x32Be343B94f860124dC4fEe278FDCBD38C102D88

## 基础功能测试

### 1. 测试获取当前区块号
**测试目的**：验证应用能否正确连接到以太坊网络并获取最新区块信息

**测试步骤**：
1. 启动应用
2. 使用浏览器访问：`http://localhost:8081/api/wallet/block-number`
3. 或使用curl命令：
   ```bash
   curl -X GET http://localhost:8081/api/wallet/block-number
   ```

**预期结果**：
```json
{
  "blockNumber": 12345678,
  "timestamp": "2025-01-01T12:00:00Z"
}
```

**成功标志**：
- 返回HTTP状态码200
- 返回JSON格式数据包含blockNumber和timestamp字段
- blockNumber为正整数

### 2. 测试单个钱包余额查询
**测试目的**：验证应用能否查询指定钱包地址的ETH余额

**测试步骤**：
1. 使用浏览器访问：
   `http://localhost:8081/api/wallet/balance/0x742d35Cc6634C0532925a3b8D91D0a74b4A3Bb31`
2. 或使用curl命令：
   ```bash
   curl -X GET http://localhost:8081/api/wallet/balance/0x742d35Cc6634C0532925a3b8D91D0a74b4A3Bb31
   ```

**预期结果**：
```json
{
  "address": "0x742d35Cc6634C0532925a3b8D91D0a74b4A3Bb31",
  "balance": 123.456789,
  "unit": "ETH",
  "timestamp": "2025-01-01T12:00:00Z"
}
```

**成功标志**：
- 返回HTTP状态码200
- 返回JSON格式数据包含address、balance、unit和timestamp字段
- balance为数字格式

### 3. 测试无效地址处理
**测试目的**：验证应用能否正确处理无效的钱包地址

**测试步骤**：
1. 使用无效地址访问：
   `http://localhost:8081/api/wallet/balance/invalid_address`
2. 或使用curl命令：
   ```bash
   curl -X GET http://localhost:8081/api/wallet/balance/invalid_address
   ```

**预期结果**：
```json
{
  "error": "Invalid Ethereum address format"
}
```

**成功标志**：
- 返回HTTP状态码400
- 返回JSON格式数据包含error字段

### 4. 测试批量钱包余额查询
**测试目的**：验证应用能否同时查询多个钱包地址的余额

**测试步骤**：
1. 使用Postman或curl发送POST请求：
   ```bash
   curl -X POST http://localhost:8081/api/wallet/balances \
        -H "Content-Type: application/json" \
        -d '{"addresses":["0x742d35Cc6634C0532925a3b8D91D0a74b4A3Bb31","0xbe0eb53f46cd790cd13851d5eff43d12404d33e8"]}'
   ```

**预期结果**：
```json
{
  "balances": [
    {
      "address": "0x742d35Cc6634C0532925a3b8D91D0a74b4A3Bb31",
      "balance": 123.456789,
      "unit": "ETH"
    },
    {
      "address": "0xbe0eb53f46cd790cd13851d5eff43d12404d33e8",
      "balance": 456.789123,
      "unit": "ETH"
    }
  ],
  "timestamp": "2025-01-01T12:00:00Z"
}
```

**成功标志**：
- 返回HTTP状态码200
- 返回JSON格式数据包含balances数组和timestamp字段
- balances数组中每个元素都有address、balance和unit字段

### 5. 测试空地址列表处理
**测试目的**：验证应用能否正确处理空的地址列表

**测试步骤**：
1. 发送POST请求，但不提供地址列表或提供空列表：
   ```bash
   curl -X POST http://localhost:8081/api/wallet/balances \
        -H "Content-Type: application/json" \
        -d '{"addresses":[]}'
   ```

**预期结果**：
```json
{
  "error": "Addresses list is required"
}
```

**成功标志**：
- 返回HTTP状态码400
- 返回JSON格式数据包含error字段

## 交易监控功能测试

### 1. 添加监控钱包
**测试目的**：验证能否成功添加钱包地址到监控列表

**测试步骤**：
1. 使用Postman或curl发送POST请求：
   ```bash
   curl -X POST http://localhost:8081/api/monitor/add-wallet \
        -H "Content-Type: application/json" \
        -d '{"address":"0x742d35Cc6634C0532925a3b8D91D0a74b4A3Bb31"}'
   ```

**预期结果**：
```json
{
  "message": "成功添加监控钱包地址: 0x742d35Cc6634C0532925a3b8D91D0a74b4A3Bb31"
}
```

**成功标志**：
- 返回HTTP状态码200
- 返回JSON格式数据包含message字段
- 控制台输出相关信息

### 2. 查看监控钱包列表
**测试目的**：验证能否正确获取当前监控的钱包列表

**测试步骤**：
1. 使用浏览器或curl发送GET请求：
   ```bash
   curl -X GET http://localhost:8081/api/monitor/wallets
   ```

**预期结果**：
```json
{
  "wallets": [
    "0x742d35Cc6634C0532925a3b8D91D0a74b4A3Bb31"
  ]
}
```

**成功标志**：
- 返回HTTP状态码200
- 返回JSON格式数据包含wallets数组
- 数组中包含刚才添加的钱包地址

### 3. 移除监控钱包
**测试目的**：验证能否成功从监控列表中移除钱包地址

**测试步骤**：
1. 使用Postman或curl发送POST请求：
   ```bash
   curl -X POST http://localhost:8081/api/monitor/remove-wallet \
        -H "Content-Type: application/json" \
        -d '{"address":"0x742d35Cc6634C0532925a3b8D91D0a74b4A3Bb31"}'
   ```

**预期结果**：
```json
{
  "message": "成功移除监控钱包地址: 0x742d35Cc6634C0532925a3b8D91D0a74b4A3Bb31"
}
```

**成功标志**：
- 返回HTTP状态码200
- 返回JSON格式数据包含message字段
- 控制台输出相关信息

### 4. 验证监控功能
**测试目的**：验证交易监控功能是否正常工作

**测试步骤**：
1. 添加一个钱包地址到监控列表
2. 观察控制台输出，等待约30秒
3. 查看是否有交易提醒信息输出

**预期结果**：
- 控制台会显示"检查区块 #XXXXXX 中的交易..."信息
- 如果监控的钱包有交易，会显示相应的提醒信息

**成功标志**：
- 系统定期检查新区块（默认每30秒）
- 发现匹配交易时能正确输出提醒信息

## 性能和异常测试

### 1. 网络异常处理测试
**测试目的**：验证应用在网络异常情况下的处理能力

**测试步骤**：
1. 断开网络连接
2. 尝试访问任何API接口
3. 观察返回结果

**预期结果**：
- 返回适当的错误信息
- 应用不会崩溃

### 2. 大量并发请求测试
**测试目的**：验证应用在高并发情况下的稳定性

**测试步骤**：
1. 使用工具发送大量并发请求
2. 观察应用响应和系统资源使用情况

**预期结果**：
- 应用能够处理并发请求
- 不会出现内存泄漏或系统崩溃

## 自动化测试脚本

### 使用curl进行完整测试
您可以使用以下脚本来自动化测试大部分功能：

```bash
#!/bin/bash

echo "=== ETH钱包追踪器测试脚本 ==="

# 测试获取当前区块号
echo "1. 测试获取当前区块号:"
curl -s -X GET http://localhost:8081/api/wallet/block-number
echo -e "\n"

# 测试单个钱包余额查询
echo "2. 测试单个钱包余额查询:"
curl -s -X GET http://localhost:8081/api/wallet/balance/0x742d35Cc6634C0532925a3b8D91D0a74b4A3Bb31
echo -e "\n"

# 测试无效地址处理
echo "3. 测试无效地址处理:"
curl -s -X GET http://localhost:8081/api/wallet/balance/invalid_address
echo -e "\n"

# 测试批量钱包余额查询
echo "4. 测试批量钱包余额查询:"
curl -s -X POST http://localhost:8081/api/wallet/balances \
     -H "Content-Type: application/json" \
     -d '{"addresses":["0x742d35Cc6634C0532925a3b8D91D0a74b4A3Bb31","0xbe0eb53f46cd790cd13851d5eff43d12404d33e8"]'
echo -e "\n"

# 测试添加监控钱包
echo "5. 测试添加监控钱包:"
curl -s -X POST http://localhost:8081/api/monitor/add-wallet \
     -H "Content-Type: application/json" \
     -d '{"address":"0x742d35Cc6634C0532925a3b8D91D0a74b4A3Bb31"}'
echo -e "\n"

# 测试查看监控钱包列表
echo "6. 测试查看监控钱包列表:"
curl -s -X GET http://localhost:8081/api/monitor/wallets
echo -e "\n"

# 测试移除监控钱包
echo "7. 测试移除监控钱包:"
curl -s -X POST http://localhost:8081/api/monitor/remove-wallet \
     -H "Content-Type: application/json" \
     -d '{"address":"0x742d35Cc6634C0532925a3b8D91D0a74b4A3Bb31"}'
echo -e "\n"

echo "=== 测试完成 ==="
```

保存为test.sh文件，给予执行权限后运行：
```bash
chmod +x test.sh
./test.sh
```

## 测试结果分析

### 成功标准
1. 所有API接口都能正常响应
2. 返回数据格式正确
3. 错误处理机制正常工作
4. 交易监控功能按预期运行
5. 系统在异常情况下表现稳定

### 故障排查
如果测试失败，请按照以下步骤排查：

1. **检查应用是否正常运行**
   - 查看控制台是否有错误信息
   - 确认应用已完全启动

2. **检查网络连接**
   - 确认可以访问互联网
   - 确认防火墙未阻止应用

3. **检查端口占用**
   - 确认8081端口未被其他应用占用
   - 必要时修改端口号

4. **检查依赖项**
   - 确认所有Maven依赖已正确下载
   - 重新导入项目依赖

通过以上全面的测试，您可以确保ETH钱包追踪器项目的所有功能都正常工作。