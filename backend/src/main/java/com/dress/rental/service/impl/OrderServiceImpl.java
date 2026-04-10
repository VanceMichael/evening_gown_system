package com.dress.rental.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dress.rental.common.Constants;
import com.dress.rental.dto.OrderDTO;
import com.dress.rental.entity.Dress;
import com.dress.rental.entity.DressSize;
import com.dress.rental.entity.Order;
import com.dress.rental.entity.OrderItem;
import com.dress.rental.exception.BusinessException;
import com.dress.rental.mapper.DressMapper;
import com.dress.rental.mapper.DressSizeMapper;
import com.dress.rental.mapper.OrderItemMapper;
import com.dress.rental.mapper.OrderMapper;
import com.dress.rental.service.OrderService;
import com.dress.rental.util.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 订单服务实现
 */
@Slf4j
@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    @Resource
    private OrderMapper orderMapper;

    @Resource
    private OrderItemMapper orderItemMapper;

    @Resource
    private DressMapper dressMapper;

    @Resource
    private DressSizeMapper dressSizeMapper;

    @Override
    public IPage<Order> pageOrders(Integer pageNum, Integer pageSize, Long userId, String orderNo, Integer status) {
        IPage<Order> page = orderMapper.selectOrderPage(new Page<>(pageNum, pageSize), userId, orderNo, status);
        // 查询订单项
        for (Order order : page.getRecords()) {
            List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                    .eq(OrderItem::getOrderId, order.getId()));
            order.setItems(items);
        }
        return page;
    }

    @Override
    public Order getDetail(Long id) {
        Order order = orderMapper.selectOrderDetail(id);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        Long currentUserId = UserContext.getUserId();
        Integer role = UserContext.getRole();
        if (role == null || role < Constants.UserRole.ADMIN) {
            if (!order.getUserId().equals(currentUserId)) {
                throw new BusinessException(403, "无权查看此订单");
            }
        }

        List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, id));
        order.setItems(items);
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order createOrder(OrderDTO dto) {
        Long userId = UserContext.getUserId();

        // 检查是否有租赁商品
        boolean hasRentalItems = dto.getItems().stream()
                .anyMatch(item -> item.getType() != null && item.getType() == Constants.OrderType.RENTAL);

        // 如果有租赁商品，验证租赁开始时间
        if (hasRentalItems) {
            if (dto.getRentalStart() == null) {
                throw new BusinessException("租赁开始时间不能为空");
            }
        }

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setOrderType(dto.getOrderType());
        order.setReceiverName(dto.getReceiverName());
        order.setReceiverPhone(dto.getReceiverPhone());
        order.setReceiverAddress(dto.getReceiverAddress());
        order.setRemark(dto.getRemark());
        order.setRentalStart(dto.getRentalStart());
        order.setRentalEnd(dto.getRentalEnd());
        order.setStatus(Constants.OrderStatus.PENDING_PAYMENT);

        BigDecimal totalAmount = BigDecimal.ZERO;

        // 计算总金额
        for (OrderDTO.OrderItemDTO itemDTO : dto.getItems()) {
            Dress dress = dressMapper.selectById(itemDTO.getDressId());
            if (dress == null) {
                throw new BusinessException("礼服不存在: " + itemDTO.getDressId());
            }
            if (dress.getStatus() != Constants.Status.ENABLED) {
                throw new BusinessException("礼服已下架: " + dress.getName());
            }
            
            // 验证尺码库存
            DressSize dressSize = dressSizeMapper.selectOne(new LambdaQueryWrapper<DressSize>()
                    .eq(DressSize::getDressId, itemDTO.getDressId())
                    .eq(DressSize::getSize, itemDTO.getSize()));
            if (dressSize == null) {
                throw new BusinessException("尺码不存在: " + dress.getName() + " - " + itemDTO.getSize());
            }
            if (dressSize.getStock() < itemDTO.getQuantity()) {
                throw new BusinessException("尺码库存不足: " + dress.getName() + " - " + itemDTO.getSize());
            }

            // 根据每个商品的类型计算价格
            int itemType = itemDTO.getType() != null ? itemDTO.getType() : Constants.OrderType.PURCHASE;
            BigDecimal price;
            if (itemType == Constants.OrderType.RENTAL) {
                // 租赁价格 = 租赁单价 * 天数
                int rentalDays = itemDTO.getRentalDays() != null && itemDTO.getRentalDays() > 0 ? itemDTO.getRentalDays() : 1;
                price = dress.getRentalPrice().multiply(BigDecimal.valueOf(rentalDays));
            } else {
                // 购买价格
                price = dress.getPrice();
            }

            totalAmount = totalAmount.add(price.multiply(BigDecimal.valueOf(itemDTO.getQuantity())));
        }

        order.setTotalAmount(totalAmount);
        order.setPaidAmount(BigDecimal.ZERO);
        save(order);

        // 保存订单项并扣减库存
        for (OrderDTO.OrderItemDTO itemDTO : dto.getItems()) {
            Dress dress = dressMapper.selectById(itemDTO.getDressId());

            // 根据每个商品的类型计算价格
            int itemType = itemDTO.getType() != null ? itemDTO.getType() : Constants.OrderType.PURCHASE;
            int rentalDays = itemDTO.getRentalDays() != null && itemDTO.getRentalDays() > 0 ? itemDTO.getRentalDays() : 0;
            
            BigDecimal price;
            if (itemType == Constants.OrderType.RENTAL) {
                int days = rentalDays > 0 ? rentalDays : 1;
                price = dress.getRentalPrice().multiply(BigDecimal.valueOf(days));
            } else {
                price = dress.getPrice();
            }

            OrderItem item = new OrderItem();
            item.setOrderId(order.getId());
            item.setDressId(dress.getId());
            item.setDressName(dress.getName());
            item.setDressImage(dress.getMainImage());
            item.setSize(itemDTO.getSize());
            item.setQuantity(itemDTO.getQuantity());
            item.setType(itemType);
            item.setRentalDays(rentalDays);
            item.setPrice(price);
            item.setSubtotal(price.multiply(BigDecimal.valueOf(itemDTO.getQuantity())));
            orderItemMapper.insert(item);

            // 扣减尺码库存
            DressSize dressSize = dressSizeMapper.selectOne(new LambdaQueryWrapper<DressSize>()
                    .eq(DressSize::getDressId, itemDTO.getDressId())
                    .eq(DressSize::getSize, itemDTO.getSize()));
            if (dressSize != null) {
                dressSize.setStock(dressSize.getStock() - itemDTO.getQuantity());
                dressSizeMapper.updateById(dressSize);
            }
            
            // 同步更新总库存
            dress.setStock(dress.getStock() - itemDTO.getQuantity());
            dressMapper.updateById(dress);
        }

        log.info("创建订单成功: orderNo={}, userId={}", order.getOrderNo(), userId);
        return order;
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        Order order = getById(id);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        order.setStatus(status);

        // 根据状态更新相关时间
        LocalDateTime now = LocalDateTime.now();
        switch (status) {
            case Constants.OrderStatus.PAID:
                order.setPaymentTime(now);
                break;
            case Constants.OrderStatus.SHIPPED:
                order.setShipTime(now);
                break;
            case Constants.OrderStatus.RECEIVED:
                order.setReceiveTime(now);
                break;
        }

        updateById(order);
        log.info("更新订单状态: orderId={}, status={}", id, status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long id) {
        Order order = getById(id);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        Long currentUserId = UserContext.getUserId();
        Integer role = UserContext.getRole();
        if (role == null || role < Constants.UserRole.ADMIN) {
            if (!order.getUserId().equals(currentUserId)) {
                throw new BusinessException(403, "无权操作此订单");
            }
        }

        if (order.getStatus() != Constants.OrderStatus.PENDING_PAYMENT) {
            throw new BusinessException("当前订单状态不可取消");
        }

        order.setStatus(Constants.OrderStatus.CANCELLED);
        updateById(order);

        // 恢复库存
        List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, id));
        for (OrderItem item : items) {
            // 恢复尺码库存
            DressSize dressSize = dressSizeMapper.selectOne(new LambdaQueryWrapper<DressSize>()
                    .eq(DressSize::getDressId, item.getDressId())
                    .eq(DressSize::getSize, item.getSize()));
            if (dressSize != null) {
                dressSize.setStock(dressSize.getStock() + item.getQuantity());
                dressSizeMapper.updateById(dressSize);
            }
            
            // 恢复总库存
            Dress dress = dressMapper.selectById(item.getDressId());
            if (dress != null) {
                dress.setStock(dress.getStock() + item.getQuantity());
                dressMapper.updateById(dress);
            }
        }

        log.info("取消订单: orderId={}", id);
    }

    @Override
    public IPage<Order> getMyOrders(Integer pageNum, Integer pageSize, Integer status) {
        Long userId = UserContext.getUserId();
        return pageOrders(pageNum, pageSize, userId, null, status);
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime todayStart = now.toLocalDate().atStartOfDay();
        LocalDateTime monthStart = now.withDayOfMonth(1).toLocalDate().atStartOfDay();

        // 今日订单数
        stats.put("todayOrders", orderMapper.countOrders(null, todayStart, now));
        // 今日销售额
        stats.put("todaySales", orderMapper.sumSalesAmount(todayStart, now));
        // 本月订单数
        stats.put("monthOrders", orderMapper.countOrders(null, monthStart, now));
        // 本月销售额
        stats.put("monthSales", orderMapper.sumSalesAmount(monthStart, now));
        // 待处理订单
        stats.put("pendingOrders", orderMapper.countOrders(Constants.OrderStatus.PAID, null, null));

        // 近7天订单趋势
        LocalDateTime weekStart = now.minusDays(6).toLocalDate().atStartOfDay();
        stats.put("orderTrend", orderMapper.countOrdersByDate(weekStart, now));
        stats.put("salesTrend", orderMapper.sumSalesByDate(weekStart, now));

        return stats;
    }

    private String generateOrderNo() {
        return "DR" + System.currentTimeMillis() + IdUtil.fastSimpleUUID().substring(0, 6).toUpperCase();
    }
}
