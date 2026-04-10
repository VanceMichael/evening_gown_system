package com.dress.rental.controller;

import com.dress.rental.annotation.AdminOnly;
import com.dress.rental.annotation.OperationLog;
import com.dress.rental.common.PageResult;
import com.dress.rental.common.Result;
import com.dress.rental.dto.OrderDTO;
import com.dress.rental.entity.Order;
import com.dress.rental.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.Map;

/**
 * 订单控制器
 */
@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Resource
    private OrderService orderService;

    @AdminOnly
    @GetMapping("/list")
    public Result<PageResult<Order>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Integer status) {
        return Result.success(PageResult.of(orderService.pageOrders(pageNum, pageSize, userId, orderNo, status)));
    }

    /**
     * 订单详情
     */
    @GetMapping("/{id}")
    public Result<Order> detail(@PathVariable Long id) {
        return Result.success(orderService.getDetail(id));
    }

    /**
     * 创建订单
     */
    @PostMapping
    @OperationLog(module = "订单管理", operation = "创建订单")
    public Result<Order> create(@Valid @RequestBody OrderDTO dto) {
        return Result.success(orderService.createOrder(dto));
    }

    @AdminOnly
    @PutMapping("/{id}/status")
    @OperationLog(module = "订单管理", operation = "更新订单状态")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        orderService.updateStatus(id, params.get("status"));
        return Result.success();
    }

    /**
     * 取消订单
     */
    @DeleteMapping("/{id}")
    @OperationLog(module = "订单管理", operation = "取消订单")
    public Result<Void> cancel(@PathVariable Long id) {
        orderService.cancelOrder(id);
        return Result.success();
    }

    /**
     * 我的订单
     */
    @GetMapping("/my")
    public Result<PageResult<Order>> myOrders(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        return Result.success(PageResult.of(orderService.getMyOrders(pageNum, pageSize, status)));
    }

    @AdminOnly
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        return Result.success(orderService.getStatistics());
    }
}
