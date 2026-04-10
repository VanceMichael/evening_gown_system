package com.dress.rental.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dress.rental.entity.Payment;

import java.util.Map;

/**
 * 支付服务接口
 */
public interface PaymentService extends IService<Payment> {

    /**
     * 创建支付
     */
    Map<String, Object> createPayment(String orderNo, Integer paymentMethod);

    /**
     * 支付回调
     */
    void handleCallback(String paymentNo, boolean success);

    /**
     * 查询支付状态
     */
    Payment getPaymentStatus(String orderNo);
}
