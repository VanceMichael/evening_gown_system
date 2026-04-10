package com.dress.rental.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dress.rental.common.Constants;
import com.dress.rental.common.Result;
import com.dress.rental.entity.Dress;
import com.dress.rental.entity.Order;
import com.dress.rental.entity.User;
import com.dress.rental.mapper.DressMapper;
import com.dress.rental.mapper.OrderMapper;
import com.dress.rental.mapper.UserMapper;
import com.dress.rental.service.OrderService;
import org.springframework.web.bind.annotation.*;

import com.dress.rental.annotation.AdminOnly;
import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 数据统计控制器
 */
@AdminOnly
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Resource
    private UserMapper userMapper;

    @Resource
    private DressMapper dressMapper;

    @Resource
    private OrderMapper orderMapper;

    @Resource
    private OrderService orderService;

    /**
     * 仪表盘数据
     */
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        Map<String, Object> data = new HashMap<>();

        // 用户总数
        Long userCount = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getRole, Constants.UserRole.USER));
        data.put("userCount", userCount);

        // 礼服总数
        Long dressCount = dressMapper.selectCount(new LambdaQueryWrapper<Dress>()
                .eq(Dress::getStatus, Constants.Status.ENABLED));
        data.put("dressCount", dressCount);

        // 订单统计
        Map<String, Object> orderStats = orderService.getStatistics();
        data.putAll(orderStats);

        return Result.success(data);
    }

    /**
     * 销售统计
     */
    @GetMapping("/sales")
    public Result<Map<String, Object>> sales(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        Map<String, Object> data = new HashMap<>();

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start = startDate != null ? LocalDateTime.parse(startDate + "T00:00:00") : now.minusDays(30);
        LocalDateTime end = endDate != null ? LocalDateTime.parse(endDate + "T23:59:59") : now;

        // 销售额趋势
        data.put("salesTrend", orderMapper.sumSalesByDate(start, end));
        // 订单趋势
        data.put("orderTrend", orderMapper.countOrdersByDate(start, end));
        // 总销售额
        BigDecimal totalSales = orderMapper.sumSalesAmount(start, end);
        data.put("totalSales", totalSales);
        // 订单总数
        Long totalOrders = orderMapper.countOrders(null, start, end);
        data.put("totalOrders", totalOrders);

        return Result.success(data);
    }

    /**
     * 订单统计
     */
    @GetMapping("/orders")
    public Result<Map<String, Object>> orders() {
        Map<String, Object> data = new HashMap<>();

        // 各状态订单数
        data.put("pendingPayment", orderMapper.countOrders(Constants.OrderStatus.PENDING_PAYMENT, null, null));
        data.put("paid", orderMapper.countOrders(Constants.OrderStatus.PAID, null, null));
        data.put("shipped", orderMapper.countOrders(Constants.OrderStatus.SHIPPED, null, null));
        data.put("received", orderMapper.countOrders(Constants.OrderStatus.RECEIVED, null, null));
        data.put("completed", orderMapper.countOrders(Constants.OrderStatus.COMPLETED, null, null));
        data.put("cancelled", orderMapper.countOrders(Constants.OrderStatus.CANCELLED, null, null));

        return Result.success(data);
    }

    /**
     * 用户统计
     */
    @GetMapping("/users")
    public Result<Map<String, Object>> users() {
        Map<String, Object> data = new HashMap<>();

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime todayStart = now.toLocalDate().atStartOfDay();
        LocalDateTime monthStart = now.withDayOfMonth(1).toLocalDate().atStartOfDay();

        // 总用户数
        Long total = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getRole, Constants.UserRole.USER));
        data.put("total", total);

        // 今日新增
        Long todayNew = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getRole, Constants.UserRole.USER)
                .ge(User::getCreateTime, todayStart));
        data.put("todayNew", todayNew);

        // 本月新增
        Long monthNew = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getRole, Constants.UserRole.USER)
                .ge(User::getCreateTime, monthStart));
        data.put("monthNew", monthNew);

        return Result.success(data);
    }
}
