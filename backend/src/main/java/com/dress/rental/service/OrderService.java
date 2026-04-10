package com.dress.rental.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dress.rental.dto.OrderDTO;
import com.dress.rental.entity.Order;

import java.util.Map;

/**
 * 订单服务接口
 */
public interface OrderService extends IService<Order> {

    /**
     * 分页查询订单
     */
    IPage<Order> pageOrders(Integer pageNum, Integer pageSize, Long userId, String orderNo, Integer status);

    /**
     * 获取订单详情
     */
    Order getDetail(Long id);

    /**
     * 创建订单
     */
    Order createOrder(OrderDTO dto);

    /**
     * 更新订单状态
     */
    void updateStatus(Long id, Integer status);

    /**
     * 取消订单
     */
    void cancelOrder(Long id);

    /**
     * 获取我的订单
     */
    IPage<Order> getMyOrders(Integer pageNum, Integer pageSize, Integer status);

    /**
     * 订单统计
     */
    Map<String, Object> getStatistics();
}
