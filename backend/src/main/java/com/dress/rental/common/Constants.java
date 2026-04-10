package com.dress.rental.common;

/**
 * 系统常量
 */
public interface Constants {

    /**
     * 用户角色
     */
    interface UserRole {
        int USER = 0;       // 普通用户
        int ADMIN = 1;      // 管理员
        int SUPER_ADMIN = 2; // 超级管理员
    }

    /**
     * 用户状态
     */
    interface UserStatus {
        int DISABLED = 0;   // 禁用
        int ENABLED = 1;    // 启用
    }

    /**
     * 通用状态
     */
    interface Status {
        int DISABLED = 0;   // 禁用
        int ENABLED = 1;    // 启用
    }

    /**
     * 订单类型
     */
    interface OrderType {
        int PURCHASE = 1;   // 购买
        int RENTAL = 2;     // 租赁
    }

    /**
     * 订单状态
     */
    interface OrderStatus {
        int PENDING_PAYMENT = 0;    // 待支付
        int PAID = 1;               // 已支付
        int SHIPPED = 2;            // 已发货
        int RECEIVED = 3;           // 已收货
        int COMPLETED = 4;          // 已完成
        int CANCELLED = 5;          // 已取消
        int REFUNDING = 6;          // 退款中
        int REFUNDED = 7;           // 已退款
    }

    /**
     * 预约状态
     */
    interface AppointmentStatus {
        int PENDING = 0;    // 待确认
        int CONFIRMED = 1;  // 已确认
        int COMPLETED = 2;  // 已完成
        int CANCELLED = 3;  // 已取消
    }

    /**
     * 支付方式
     */
    interface PaymentMethod {
        int WECHAT = 1;     // 微信支付
        int ALIPAY = 2;     // 支付宝
        int BALANCE = 3;    // 余额支付
    }

    /**
     * 支付状态
     */
    interface PaymentStatus {
        int PENDING = 0;    // 待支付
        int SUCCESS = 1;    // 支付成功
        int FAILED = 2;     // 支付失败
        int REFUNDED = 3;   // 已退款
    }

    /**
     * 评价状态
     */
    interface ReviewStatus {
        int PENDING = 0;    // 待审核
        int APPROVED = 1;   // 已通过
        int REJECTED = 2;   // 已拒绝
    }

    /**
     * Redis Key 前缀
     */
    interface RedisKey {
        String USER_TOKEN = "user:token:";
        String USER_INFO = "user:info:";
        String DRESS_VIEW = "dress:view:";
        String HOT_DRESS = "dress:hot";
        String RECOMMEND_DRESS = "dress:recommend:";
        String TOKEN_BLACKLIST = "token:blacklist:";
    }

    /**
     * Token 相关
     */
    interface Token {
        String HEADER = "Authorization";
        String PREFIX = "Bearer ";
    }
}
