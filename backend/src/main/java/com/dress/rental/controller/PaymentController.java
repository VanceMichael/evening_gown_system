package com.dress.rental.controller;

import com.dress.rental.annotation.AdminOnly;
import com.dress.rental.annotation.OperationLog;
import com.dress.rental.common.Result;
import com.dress.rental.entity.Payment;
import com.dress.rental.service.PaymentService;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.Map;

/**
 * 支付控制器
 */
@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    @Resource
    private PaymentService paymentService;

    /**
     * 创建支付
     */
    @PostMapping("/create")
    @OperationLog(module = "支付管理", operation = "创建支付")
    public Result<Map<String, Object>> create(@RequestBody Map<String, Object> params) {
        String orderNo = (String) params.get("orderNo");
        Integer paymentMethod = (Integer) params.get("paymentMethod");
        return Result.success(paymentService.createPayment(orderNo, paymentMethod));
    }

    @AdminOnly
    @PostMapping("/callback")
    public Result<Void> callback(@RequestBody Map<String, Object> params) {
        String paymentNo = (String) params.get("paymentNo");
        Boolean success = (Boolean) params.get("success");
        paymentService.handleCallback(paymentNo, success != null && success);
        return Result.success();
    }

    /**
     * 查询支付状态
     */
    @GetMapping("/{orderNo}/status")
    public Result<Payment> status(@PathVariable String orderNo) {
        return Result.success(paymentService.getPaymentStatus(orderNo));
    }
}
