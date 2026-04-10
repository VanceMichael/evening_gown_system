package com.dress.rental.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dress.rental.common.Constants;
import com.dress.rental.entity.Dress;
import com.dress.rental.entity.Order;
import com.dress.rental.entity.OrderItem;
import com.dress.rental.entity.Payment;
import com.dress.rental.exception.BusinessException;
import com.dress.rental.mapper.DressMapper;
import com.dress.rental.mapper.OrderItemMapper;
import com.dress.rental.mapper.OrderMapper;
import com.dress.rental.mapper.PaymentMapper;
import com.dress.rental.service.PaymentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 支付服务实现
 */
@Slf4j
@Service
public class PaymentServiceImpl extends ServiceImpl<PaymentMapper, Payment> implements PaymentService {

    @Resource
    private OrderMapper orderMapper;

    @Resource
    private OrderItemMapper orderItemMapper;

    @Resource
    private DressMapper dressMapper;

    @Override
    public Map<String, Object> createPayment(String orderNo, Integer paymentMethod) {
        Order order = orderMapper.selectOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getOrderNo, orderNo));
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() != Constants.OrderStatus.PENDING_PAYMENT) {
            throw new BusinessException("订单状态异常，当前状态: " + order.getStatus());
        }

        // 检查是否已有支付记录
        Payment existingPayment = getOne(new LambdaQueryWrapper<Payment>()
                .eq(Payment::getOrderNo, orderNo)
                .eq(Payment::getStatus, Constants.PaymentStatus.PENDING));

        // 创建支付记录
        Payment payment = new Payment();
        payment.setOrderId(order.getId());
        payment.setOrderNo(orderNo);
        payment.setPaymentNo(generatePaymentNo());
        payment.setAmount(order.getTotalAmount());
        payment.setPaymentMethod(paymentMethod);
        payment.setStatus(Constants.PaymentStatus.PENDING);
        save(payment);

        // 模拟返回支付信息
        Map<String, Object> result = new HashMap<>();
        result.put("paymentNo", payment.getPaymentNo());
        result.put("amount", payment.getAmount());
        result.put("paymentMethod", paymentMethod);
        
        // 模拟支付二维码（实际应调用支付接口）
        if (paymentMethod == Constants.PaymentMethod.WECHAT) {
            result.put("qrCode", "https://example.com/wechat/pay/" + payment.getPaymentNo());
        } else if (paymentMethod == Constants.PaymentMethod.ALIPAY) {
            result.put("qrCode", "https://example.com/alipay/pay/" + payment.getPaymentNo());
        }

        log.info("创建支付: paymentNo={}, orderNo={}", payment.getPaymentNo(), orderNo);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleCallback(String paymentNo, boolean success) {
        Payment payment = getOne(new LambdaQueryWrapper<Payment>()
                .eq(Payment::getPaymentNo, paymentNo));
        if (payment == null) {
            throw new BusinessException("支付记录不存在");
        }

        if (payment.getStatus() != Constants.PaymentStatus.PENDING) {
            log.warn("支付记录状态已变更: paymentNo={}", paymentNo);
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        if (success) {
            payment.setStatus(Constants.PaymentStatus.SUCCESS);
            payment.setPaymentTime(now);
            updateById(payment);

            // 更新订单状态
            Order order = orderMapper.selectById(payment.getOrderId());
            order.setStatus(Constants.OrderStatus.PAID);
            order.setPaidAmount(payment.getAmount());
            order.setPaymentTime(now);
            orderMapper.updateById(order);

            // 更新销量
            List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                    .eq(OrderItem::getOrderId, order.getId()));
            for (OrderItem item : items) {
                Dress dress = dressMapper.selectById(item.getDressId());
                if (dress != null) {
                    dress.setSales(dress.getSales() + 1);
                    dressMapper.updateById(dress);
                }
            }

            log.info("支付成功: paymentNo={}, orderNo={}", paymentNo, payment.getOrderNo());
        } else {
            payment.setStatus(Constants.PaymentStatus.FAILED);
            updateById(payment);
            log.info("支付失败: paymentNo={}", paymentNo);
        }
    }

    @Override
    public Payment getPaymentStatus(String orderNo) {
        return getOne(new LambdaQueryWrapper<Payment>()
                .eq(Payment::getOrderNo, orderNo)
                .orderByDesc(Payment::getCreateTime)
                .last("LIMIT 1"));
    }

    private String generatePaymentNo() {
        return "PAY" + System.currentTimeMillis() + IdUtil.fastSimpleUUID().substring(0, 6).toUpperCase();
    }
}
