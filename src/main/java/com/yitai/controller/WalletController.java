package com.yitai.controller;

import com.yitai.service.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 钱包控制器类
 * 提供RESTful API接口用于查询ETH钱包信息
 * 
 * 该控制器是系统的前端接口层，提供了一系列RESTful API端点，
 * 允许用户通过HTTP请求查询以太坊钱包的相关信息。
 * 
 * 主要功能包括：
 * 1. 获取当前区块号
 * 2. 查询单个钱包地址的ETH余额
 * 3. 批量查询多个钱包地址的ETH余额
 * 
 * 所有接口均支持跨域请求，方便前端应用调用。
 */
@RestController
@RequestMapping("/api/wallet")
@CrossOrigin(origins = "*") // 允许跨域请求，方便前端调用
public class WalletController {

    /**
     * 钱包服务实例
     * 用于处理具体的业务逻辑，如查询余额、获取区块号等
     */
    private final WalletService walletService;

    /**
     * 构造函数注入WalletService
     * 
     * 使用构造函数注入而非字段注入，这是一种更好的实践，
     * 可以确保依赖项在对象创建时就被正确初始化。
     * 
     * @param walletService 钱包服务实例
     */
    @Autowired
    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    /**
     * 获取当前区块号
     *
     * API端点: GET /api/wallet/block-number
     * 
     * 该接口用于获取以太坊区块链的当前最新区块号，反映区块链的实时状态。
     * 
     * 成功响应示例:
     * {
     *   "blockNumber": 15732089,
     *   "timestamp": "2025-12-09T10:30:00Z"
     * }
     * 
     * 错误响应示例:
     * {
     *   "error": "Failed to fetch block number: Network error"
     * }
     *
     * @return 包含当前区块号和时间戳的响应实体
     */
    @GetMapping("/block-number")
    public ResponseEntity<Map<String, Object>> getCurrentBlockNumber() {
        try {
            Long blockNumber = walletService.getCurrentBlockNumber();
            
            Map<String, Object> response = new HashMap<>();
            response.put("blockNumber", blockNumber);
            response.put("timestamp", java.time.Instant.now().toString());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to fetch block number: " + e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    /**
     * 获取指定地址的ETH余额
     *
     * API端点: GET /api/wallet/balance/{address}
     * 
     * 该接口用于查询指定以太坊钱包地址的ETH余额。
     * 在查询前会对地址格式进行验证，确保是有效的以太坊地址。
     * 
     * 请求示例: GET /api/wallet/balance/0x742d35Cc6634C0532925a3b8D91D0a74b4A3Bb31
     * 
     * 成功响应示例:
     * {
     *   "address": "0x742d35Cc6634C0532925a3b8D91D0a74b4A3Bb31",
     *   "balance": 123.456789,
     *   "unit": "ETH",
     *   "timestamp": "2025-12-09T10:30:00Z"
     * }
     * 
     * 错误响应示例:
     * {
     *   "error": "Invalid Ethereum address format"
     * }
     *
     * @param address 以太坊钱包地址，必须是有效的42位十六进制字符串
     * @return 包含地址、余额、单位和时间戳的响应实体
     */
    @GetMapping("/balance/{address}")
    public ResponseEntity<Map<String, Object>> getEthBalance(@PathVariable String address) {
        try {
            // 验证地址格式
            if (!walletService.isValidEthereumAddress(address)) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "Invalid Ethereum address format");
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            BigDecimal balance = walletService.getEthBalance(address);
            
            Map<String, Object> response = new HashMap<>();
            response.put("address", address);
            response.put("balance", balance);
            response.put("unit", "ETH");
            response.put("timestamp", java.time.Instant.now().toString());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to fetch balance: " + e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    /**
     * 批量查询多个地址的ETH余额
     *
     * API端点: POST /api/wallet/balances
     * 
     * 该接口用于批量查询多个以太坊钱包地址的ETH余额。
     * 在查询前会对所有地址格式进行验证，确保都是有效的以太坊地址。
     * 
     * 请求体示例:
     * {
     *   "addresses": [
     *     "0x742d35Cc6634C0532925a3b8D91D0a74b4A3Bb31",
     *     "0xbe0eb53f46cd790cd13851d5eff43d12404d33e8"
     *   ]
     * }
     * 
     * 成功响应示例:
     * {
     *   "balances": [
     *     {
     *       "address": "0x742d35Cc6634C0532925a3b8D91D0a74b4A3Bb31",
     *       "balance": 123.456789,
     *       "unit": "ETH"
     *     },
     *     {
     *       "address": "0xbe0eb53f46cd790cd13851d5eff43d12404d33e8",
     *       "balance": 456.789123,
     *       "unit": "ETH"
     *     }
     *   ],
     *   "timestamp": "2025-12-09T10:30:00Z"
     * }
     * 
     * 错误响应示例:
     * {
     *   "error": "Invalid Ethereum address format: 0xInvalidAddress"
     * }
     *
     * @param request 包含地址列表的请求体，必须包含addresses字段
     * @return 包含多个地址余额信息和时间戳的响应实体
     */
    @PostMapping("/balances")
    public ResponseEntity<Map<String, Object>> getEthBalances(@RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            java.util.List<String> addresses = (java.util.List<String>) request.get("addresses");
            
            // 验证地址列表是否为空
            if (addresses == null || addresses.isEmpty()) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "Addresses list is required");
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            // 验证所有地址格式
            for (String address : addresses) {
                if (!walletService.isValidEthereumAddress(address)) {
                    Map<String, Object> errorResponse = new HashMap<>();
                    errorResponse.put("error", "Invalid Ethereum address format: " + address);
                    return ResponseEntity.badRequest().body(errorResponse);
                }
            }
            
            java.util.List<Map<String, Object>> balances = walletService.getEthBalances(addresses);
            
            Map<String, Object> response = new HashMap<>();
            response.put("balances", balances);
            response.put("timestamp", java.time.Instant.now().toString());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to fetch balances: " + e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
}