# ETH Wallet Tracker (Spring Boot 版本)

使用Java结合Spring Boot和Web3j，制作的一个简单的ETH钱包地址追踪器Web应用程序，可以查看当前ETH区块数和地址余额。

## 项目简介

这是一个基于Spring Boot的Web应用程序，提供RESTful API接口来查询以太坊区块链信息。用户可以通过HTTP请求获取当前区块号和指定地址的ETH余额。

## 技术栈

- Java 17
- Spring Boot 2.7.0
- Web3j 4.9.8 (以太坊Java库)
- Maven (项目构建工具)

## 项目结构

```
src/main/java/com/yitai/
├── EthWalletTrackerApplication.java     # Spring Boot主应用类
├── controller/
│   └── WalletController.java           # REST API控制器
├── service/
│   └── WalletService.java              # 核心业务逻辑服务
└── config/
    ├── Web3jConfig.java                # Web3j配置类
    └── WebConfig.java                  # Web配置类

src/main/resources/
├── application.yml                     # 应用配置文件
```

## API接口说明

### 1. 获取当前区块号

```
GET /api/wallet/block-number
```

响应示例:
```json
{
  "blockNumber": 15732089,
  "timestamp": "2025-12-09T10:30:00Z"
}
```

### 2. 获取指定地址的ETH余额

```
GET /api/wallet/balance/{address}
```

请求示例:
```
GET /api/wallet/balance/0x742d35Cc6634C0532925a3b8D91D0a74b4A3Bb31
```

响应示例:
```json
{
  "address": "0x742d35Cc6634C0532925a3b8D91D0a74b4A3Bb31",
  "balance": 123.456789,
  "unit": "ETH",
  "timestamp": "2025-12-09T10:30:00Z"
}
```

### 3. 批量查询多个地址的ETH余额

```
POST /api/wallet/balances
```

请求体示例:
```json
{
  "addresses": [
    "0x742d35Cc6634C0532925a3b8D91D0a74b4A3Bb31",
    "0xbe0eb53f46cd790cd13851d5eff43d12404d33e8"
  ]
}
```

响应示例:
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
  "timestamp": "2025-12-09T10:30:00Z"
}
```

## 如何运行项目

1. 确保已安装Java 17和Maven
2. 在项目根目录下执行以下命令：

```bash
# 编译项目
mvn clean compile

# 运行项目
mvn spring-boot:run
```

或者打包成jar文件运行：

```bash
# 打包项目
mvn clean package

# 运行jar文件
java -jar target/eth-wallet-tracker-1.0.0.jar
```

3. 项目启动后，访问 `http://localhost:8080` 即可使用API

## 使用Postman测试API

1. 安装Postman
2. 创建新的请求：
   - 选择GET方法，输入URL: `http://localhost:8080/api/wallet/block-number`
   - 点击Send按钮发送请求
3. 测试获取余额接口：
   - 选择GET方法，输入URL: `http://localhost:8080/api/wallet/balance/0x742d35Cc6634C0532925a3b8D91D0a74b4A3Bb31`
   - 点击Send按钮发送请求
4. 测试批量查询接口：
   - 选择POST方法，输入URL: `http://localhost:8080/api/wallet/balances`
   - 在Body选项卡中选择raw和JSON格式，输入请求体
   - 点击Send按钮发送请求

## 核心知识点

### Spring Boot框架
Spring Boot是一个基于Spring框架的快速开发脚手架，具有以下特点：
- 自动配置：根据类路径中的依赖自动配置应用程序
- 独立运行：内嵌Tomcat、Jetty等服务器，可直接运行jar文件
- 简化配置：通过少量配置即可快速搭建Web应用

### RESTful API设计
REST(Representational State Transfer)是一种软件架构风格，具有以下特点：
- 资源导向：将一切视为资源，每个资源有唯一的URI
- 统一接口：使用标准HTTP方法操作资源(GET、POST、PUT、DELETE)
- 无状态：每次请求都包含完整信息，服务器不保存客户端状态

### Web3j库
Web3j是一个轻量级、类型安全的Java和Android库，用于与以太坊网络集成：
- 提供完整的以太坊JSON-RPC客户端API实现
- 支持钱包管理、智能合约交互等功能
- 简化了与以太坊节点的通信过程

## 扩展建议

1. 添加前端界面，使用Vue.js或React构建用户友好的Web界面
2. 增加数据库支持，存储用户关注的钱包地址
3. 实现定时任务，定期检查钱包余额变化并发送通知
4. 添加更多区块链信息查询功能，如交易记录、Gas价格等
5. 支持更多区块链网络，如BSC、Polygon等

---
希望这个项目能帮助您更好地理解Web3技术和Spring Boot开发！