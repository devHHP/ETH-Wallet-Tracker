package com.yitai.controller;

import com.yitai.service.TransactionMonitorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * 监控控制器类
 * 提供RESTful API接口用于管理钱包监控功能
 * 
 * 该控制器为交易监控系统提供Web API接口，允许用户通过HTTP请求
 * 动态管理监控的钱包地址列表。主要功能包括：
 * 1. 添加需要监控的钱包地址
 * 2. 移除不再需要监控的钱包地址
 * 3. 查询当前正在监控的所有钱包地址
 * 
 * 所有接口均支持跨域请求，方便前端应用调用。
 */
@RestController
@RequestMapping("/api/monitor")
@CrossOrigin(origins = "*")
public class MonitorController {

    /**
     * 交易监控服务实例
     * 用于处理具体的监控逻辑，如添加/移除监控地址等
     */
    @Autowired
    private TransactionMonitorService transactionMonitorService;

    /**
     * 添加监控钱包地址
     *
     * API端点: POST /api/monitor/add-wallet
     *
     * 该接口用于向监控系统添加新的钱包地址。添加后，系统会监控该地址的所有交易活动。
     * 
     * 请求体示例:
     * {
     *   "address": "0x742d35Cc6634C0532925a3b8D91D0a74b4A3Bb31"
     * }
     * 
     * 成功响应示例:
     * {
     *   "message": "成功添加监控钱包地址: 0x742d35Cc6634C0532925a3b8D91D0a74b4A3Bb31"
     * }
     * 
     * 错误响应示例:
     * {
     *   "error": "钱包地址不能为空"
     * }
     *
     * @param request 包含钱包地址的请求体，必须包含address字段
     * @return 操作结果，成功时返回确认消息，失败时返回错误信息
     */
    @PostMapping("/add-wallet")
    public ResponseEntity<Map<String, Object>> addMonitoredWallet(@RequestBody Map<String, String> request) {
        try {
            String address = request.get("address");
            
            // 验证钱包地址是否为空
            if (address == null || address.isEmpty()) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "钱包地址不能为空");
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            // 调用服务添加监控钱包
            transactionMonitorService.addMonitoredWallet(address);
            
            // 构造成功响应
            Map<String, Object> response = new HashMap<>();
            response.put("message", "成功添加监控钱包地址: " + address);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            // 处理异常情况
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "添加监控钱包失败: " + e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    /**
     * 移除监控钱包地址
     *
     * API端点: POST /api/monitor/remove-wallet
     *
     * 该接口用于从监控系统中移除指定的钱包地址。移除后，系统将不再监控该地址的交易活动。
     * 
     * 请求体示例:
     * {
     *   "address": "0x742d35Cc6634C0532925a3b8D91D0a74b4A3Bb31"
     * }
     * 
     * 成功响应示例:
     * {
     *   "message": "成功移除监控钱包地址: 0x742d35Cc6634C0532925a3b8D91D0a74b4A3Bb31"
     * }
     * 
     * 错误响应示例:
     * {
     *   "error": "钱包地址不能为空"
     * }
     *
     * @param request 包含钱包地址的请求体，必须包含address字段
     * @return 操作结果，成功时返回确认消息，失败时返回错误信息
     */
    @PostMapping("/remove-wallet")
    public ResponseEntity<Map<String, Object>> removeMonitoredWallet(@RequestBody Map<String, String> request) {
        try {
            String address = request.get("address");
            
            // 验证钱包地址是否为空
            if (address == null || address.isEmpty()) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "钱包地址不能为空");
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            // 调用服务移除监控钱包
            transactionMonitorService.removeMonitoredWallet(address);
            
            // 构造成功响应
            Map<String, Object> response = new HashMap<>();
            response.put("message", "成功移除监控钱包地址: " + address);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            // 处理异常情况
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "移除监控钱包失败: " + e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    /**
     * 获取所有监控钱包地址
     *
     * API端点: GET /api/monitor/wallets
     *
     * 该接口用于查询当前系统正在监控的所有钱包地址列表。
     * 
     * 成功响应示例:
     * {
     *   "wallets": [
     *     "0x742d35Cc6634C0532925a3b8D91D0a74b4A3Bb31",
     *     "0xbe0eb53f46cd790cd13851d5eff43d12404d33e8"
     *   ]
     * }
     * 
     * 错误响应示例:
     * {
     *   "error": "获取监控钱包列表失败: NullPointerException"
     * }
     *
     * @return 监控钱包地址列表，成功时返回地址数组，失败时返回错误信息
     */
    @GetMapping("/wallets")
    public ResponseEntity<Map<String, Object>> getMonitoredWallets() {
        try {
            // 调用服务获取监控钱包列表
            Set<String> wallets = transactionMonitorService.getMonitoredWallets();
            
            // 构造成功响应
            Map<String, Object> response = new HashMap<>();
            response.put("wallets", wallets);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            // 处理异常情况
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "获取监控钱包列表失败: " + e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
}