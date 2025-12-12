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
 */
@RestController
@RequestMapping("/api/wallet")
@CrossOrigin(origins = "*") // 允许跨域请求，方便前端调用
public class WalletController {

    private final WalletService walletService;

    @Autowired
    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    /**
     * 获取当前区块号
     *
     * API端点: GET /api/wallet/block-number
     * 
     * 返回示例:
     * {
     *   "blockNumber": 15732089,
     *   "timestamp": "2025-12-09T10:30:00Z"
     * }
     *
     * @return 包含当前区块号的响应实体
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
     * 请求示例: GET /api/wallet/balance/0x742d35Cc6634C0532925a3b8D91D0a74b4A3Bb31
     * 
     * 返回示例:
     * {
     *   "address": "0x742d35Cc6634C0532925a3b8D91D0a74b4A3Bb31",
     *   "balance": 123.456789,
     *   "unit": "ETH",
     *   "timestamp": "2025-12-09T10:30:00Z"
     * }
     *
     * @param address 以太坊钱包地址
     * @return 包含地址和余额信息的响应实体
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
     * 请求体示例:
     * {
     *   "addresses": [
     *     "0x742d35Cc6634C0532925a3b8D91D0a74b4A3Bb31",
     *     "0xbe0eb53f46cd790cd13851d5eff43d12404d33e8"
     *   ]
     * }
     * 
     * 返回示例:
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
     * @param request 包含地址列表的请求体
     * @return 包含多个地址余额信息的响应实体
     */
    @PostMapping("/balances")
    public ResponseEntity<Map<String, Object>> getEthBalances(@RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            java.util.List<String> addresses = (java.util.List<String>) request.get("addresses");
            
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