# 支付结算流程代码逻辑分析

## 1. 整体流程概览

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                           支付结算完整链路                                    │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  前端 (Vue3)                                    后端 (Spring Boot)           │
│  ─────────                                    ─────────────────             │
│                                                                             │
│  1. 提交订单 ───────────────────────────────>  OrderController.create()      │
│                                                  OrderService.createOrder()  │
│                                                        ↓                     │
│                                              扣减库存、生成订单、返回orderNo   │
│                                                                             │
│  2. 创建支付 ───────────────────────────────>  PaymentController.create()    │
│     (checkout/index.vue)                         PaymentService.createPayment()│
│                                                        ↓                     │
│                                              生成支付记录、返回支付信息        │
│                                                                             │
│  3. 模拟支付 ───────────────────────────────>  PaymentController.callback()  │
│     (mockPayment)                                PaymentService.handleCallback()│
│                                                        ↓                     │
│                                              更新支付状态、订单状态、销量      │
│                                                                             │
│  4. 查询状态 ───────────────────────────────>  PaymentController.status()    │
│     (轮询/跳转)                                  返回支付状态                 │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

## 2. 详细链路分析

### 2.1 第一阶段：订单创建

**入口**: `POST /api/order`

**核心代码**: `OrderServiceImpl.createOrder()`

```java
@Override
@Transactional(rollbackFor = Exception.class)
public Order createOrder(OrderDTO dto) {
    // 1. 验证租赁商品的时间
    boolean hasRentalItems = dto.getItems().stream()
        .anyMatch(item -> item.getType() != null && item.getType() == Constants.OrderType.RENTAL);
    if (hasRentalItems && dto.getRentalStart() == null) {
        throw new BusinessException("租赁开始时间不能为空");
    }

    // 2. 生成订单基本信息
    Order order = new Order();
    order.setOrderNo(generateOrderNo());  // DR + 时间戳 + UUID
    order.setUserId(UserContext.getUserId());
    order.setStatus(Constants.OrderStatus.PENDING_PAYMENT);  // 状态: 待支付
    order.setTotalAmount(BigDecimal.ZERO);
    order.setPaidAmount(BigDecimal.ZERO);

    // 3. 计算金额并验证库存
    BigDecimal totalAmount = BigDecimal.ZERO;
    for (OrderDTO.OrderItemDTO itemDTO : dto.getItems()) {
        Dress dress = dressMapper.selectById(itemDTO.getDressId());
        
        // 验证礼服状态
        if (dress.getStatus() != Constants.Status.ENABLED) {
            throw new BusinessException("礼服已下架: " + dress.getName());
        }
        
        // 验证尺码库存
        DressSize dressSize = dressSizeMapper.selectOne(...);
        if (dressSize.getStock() < itemDTO.getQuantity()) {
            throw new BusinessException("尺码库存不足: " + dress.getName());
        }

        // 计算价格（购买/租赁）
        BigDecimal price;
        if (itemType == Constants.OrderType.RENTAL) {
            int rentalDays = itemDTO.getRentalDays() != null ? itemDTO.getRentalDays() : 1;
            price = dress.getRentalPrice().multiply(BigDecimal.valueOf(rentalDays));
        } else {
            price = dress.getPrice();
        }
        totalAmount = totalAmount.add(price.multiply(BigDecimal.valueOf(itemDTO.getQuantity())));
    }

    order.setTotalAmount(totalAmount);
    save(order);

    // 4. 保存订单项并扣减库存
    for (OrderDTO.OrderItemDTO itemDTO : dto.getItems()) {
        OrderItem item = new OrderItem();
        item.setOrderId(order.getId());
        item.setDressId(dress.getId());
        item.setPrice(price);
        item.setSubtotal(price.multiply(BigDecimal.valueOf(itemDTO.getQuantity())));
        orderItemMapper.insert(item);

        // 扣减尺码库存
        DressSize dressSize = dressSizeMapper.selectOne(...);
        dressSize.setStock(dressSize.getStock() - itemDTO.getQuantity());
        dressSizeMapper.updateById(dressSize);
        
        // 同步更新总库存
        dress.setStock(dress.getStock() - itemDTO.getQuantity());
        dressMapper.updateById(dress);
    }

    return order;
}
```

**数据流转**:
```
OrderDTO (前端) 
    ↓
Order (订单主表, status=PENDING_PAYMENT)
    ↓
OrderItem (订单项表, 多条记录)
    ↓
DressSize.stock -= quantity (扣减尺码库存)
Dress.stock -= quantity (扣减总库存)
```

### 2.2 第二阶段：创建支付

**入口**: `POST /api/payment/create`

**核心代码**: `PaymentServiceImpl.createPayment()`

```java
@Override
public Map<String, Object> createPayment(String orderNo, Integer paymentMethod) {
    // 1. 查询订单
    Order order = orderMapper.selectOne(...);
    if (order == null) throw new BusinessException("订单不存在");
    if (order.getStatus() != Constants.OrderStatus.PENDING_PAYMENT) {
        throw new BusinessException("订单状态异常");
    }

    // 2. 检查是否已有待支付记录
    Payment existingPayment = getOne(new LambdaQueryWrapper<Payment>()
        .eq(Payment::getOrderNo, orderNo)
        .eq(Payment::getStatus, Constants.PaymentStatus.PENDING));

    // 3. 创建支付记录
    Payment payment = new Payment();
    payment.setOrderId(order.getId());
    payment.setOrderNo(orderNo);
    payment.setPaymentNo(generatePaymentNo());  // PAY + 时间戳 + UUID
    payment.setAmount(order.getTotalAmount());
    payment.setPaymentMethod(paymentMethod);    // 1-微信, 2-支付宝
    payment.setStatus(Constants.PaymentStatus.PENDING);  // 状态: 待支付
    save(payment);

    // 4. 返回支付信息（模拟）
    Map<String, Object> result = new HashMap<>();
    result.put("paymentNo", payment.getPaymentNo());
    result.put("amount", payment.getAmount());
    result.put("paymentMethod", paymentMethod);
    result.put("qrCode", "https://example.com/xxx/" + payment.getPaymentNo());
    
    return result;
}
```

### 2.3 第三阶段：支付回调处理

**入口**: `POST /api/payment/callback` (AdminOnly)

**核心代码**: `PaymentServiceImpl.handleCallback()`

```java
@Override
@Transactional(rollbackFor = Exception.class)
public void handleCallback(String paymentNo, boolean success) {
    Payment payment = getOne(...);
    if (payment == null) throw new BusinessException("支付记录不存在");
    
    // 幂等性检查
    if (payment.getStatus() != Constants.PaymentStatus.PENDING) {
        log.warn("支付记录状态已变更: paymentNo={}", paymentNo);
        return;
    }

    LocalDateTime now = LocalDateTime.now();
    if (success) {
        // 1. 更新支付记录
        payment.setStatus(Constants.PaymentStatus.SUCCESS);
        payment.setPaymentTime(now);
        updateById(payment);

        // 2. 更新订单状态
        Order order = orderMapper.selectById(payment.getOrderId());
        order.setStatus(Constants.OrderStatus.PAID);
        order.setPaidAmount(payment.getAmount());
        order.setPaymentTime(now);
        orderMapper.updateById(order);

        // 3. 更新销量
        List<OrderItem> items = orderItemMapper.selectList(...);
        for (OrderItem item : items) {
            Dress dress = dressMapper.selectById(item.getDressId());
            dress.setSales(dress.getSales() + 1);
            dressMapper.updateById(dress);
        }

        log.info("支付成功: paymentNo={}, orderNo={}", paymentNo, payment.getOrderNo());
    } else {
        payment.setStatus(Constants.PaymentStatus.FAILED);
        updateById(payment);
    }
}
```

**数据流转**:
```
支付回调 (success=true)
    ↓
Payment (status: PENDING → SUCCESS, 记录 paymentTime)
    ↓
Order (status: PENDING_PAYMENT → PAID, 记录 paidAmount, paymentTime)
    ↓
Dress.sales += 1 (每个订单项对应的礼服销量+1)
```

## 3. 事务保证机制

### 3.1 事务注解使用

| 方法 | 事务注解 | 回滚策略 |
|------|----------|----------|
| `createOrder()` | `@Transactional(rollbackFor = Exception.class)` | 任何异常都回滚 |
| `handleCallback()` | `@Transactional(rollbackFor = Exception.class)` | 任何异常都回滚 |
| `createPayment()` | 无 | 非关键操作，失败可重试 |
| `cancelOrder()` | `@Transactional(rollbackFor = Exception.class)` | 任何异常都回滚 |

### 3.2 事务边界分析

```java
// createOrder 事务边界
@Transactional
public Order createOrder(OrderDTO dto) {
    save(order);                    // 插入订单
    orderItemMapper.insert(item);   // 插入订单项
    dressSizeMapper.updateById(...); // 扣减尺码库存
    dressMapper.updateById(...);     // 扣减总库存
    // 任一操作失败，全部回滚
}

// handleCallback 事务边界
@Transactional
public void handleCallback(String paymentNo, boolean success) {
    updateById(payment);            // 更新支付记录
    orderMapper.updateById(order);  // 更新订单
    dressMapper.updateById(dress);  // 更新销量
    // 任一操作失败，全部回滚
}
```

## 4. 并发安全问题分析

### 4.1 问题列表

| 问题 | 严重程度 | 位置 | 说明 |
|------|----------|------|------|
| 库存超卖 | 高 | `createOrder()` | 无并发锁，多线程同时扣减库存 |
| 重复支付 | 中 | `handleCallback()` | 无分布式锁，可能重复处理回调 |
| 订单状态竞态 | 中 | `cancelOrder()` | 支付和取消可能并发执行 |

### 4.2 库存超卖问题详解

**问题代码**:
```java
// 无锁查询库存
DressSize dressSize = dressSizeMapper.selectOne(...);
if (dressSize.getStock() < itemDTO.getQuantity()) {
    throw new BusinessException("库存不足");
}

// 扣减库存（非原子操作）
dressSize.setStock(dressSize.getStock() - itemDTO.getQuantity());
dressSizeMapper.updateById(dressSize);
```

**并发场景**:
```
线程A: 查询库存 stock=1
线程B: 查询库存 stock=1
线程A: 判断 1 >= 1，通过
线程B: 判断 1 >= 1，通过
线程A: 更新 stock = 0
线程B: 更新 stock = -1  (超卖!)
```

**解决方案**:

方案1：数据库乐观锁
```sql
UPDATE dress_size 
SET stock = stock - #{quantity}, version = version + 1
WHERE id = #{id} AND stock >= #{quantity}
```

方案2：数据库悲观锁
```java
@Select("SELECT * FROM dress_size WHERE id = #{id} FOR UPDATE")
DressSize selectByIdForUpdate(Long id);
```

方案3：Redis 分布式锁
```java
String lockKey = "order:stock:" + dressId;
RLock lock = redissonClient.getLock(lockKey);
try {
    if (lock.tryLock(3, 10, TimeUnit.SECONDS)) {
        // 扣减库存逻辑
    }
} finally {
    lock.unlock();
}
```

### 4.3 重复支付问题

**问题代码**:
```java
// handleCallback 虽然有幂等检查，但无分布式锁
if (payment.getStatus() != Constants.PaymentStatus.PENDING) {
    return;  // 幂等性检查
}
// 高并发下，多个线程可能同时通过此检查
```

**解决方案**: 添加分布式锁
```java
@Override
@Transactional
public void handleCallback(String paymentNo, boolean success) {
    String lockKey = "payment:callback:" + paymentNo;
    RLock lock = redissonClient.getLock(lockKey);
    
    try {
        if (!lock.tryLock(5, 30, TimeUnit.SECONDS)) {
            log.warn("获取锁失败，可能正在处理: paymentNo={}", paymentNo);
            return;
        }
        
        // 双重检查
        Payment payment = getOne(...);
        if (payment.getStatus() != Constants.PaymentStatus.PENDING) {
            return;
        }
        
        // 处理支付逻辑...
    } finally {
        lock.unlock();
    }
}
```

## 5. 设计缺陷与改进建议

### 5.1 支付记录重复创建问题

**当前问题**: `createPayment()` 方法在已有待支付记录时仍创建新记录

```java
// 当前代码：只是查询，没有阻止重复创建
Payment existingPayment = getOne(...);
// 直接创建新记录，不管是否存在待支付记录
Payment payment = new Payment();
save(payment);
```

**建议**: 复用待支付记录或取消旧记录
```java
if (existingPayment != null) {
    // 方案1: 返回已有的支付信息
    return buildPaymentResult(existingPayment);
    
    // 方案2: 取消旧记录，创建新记录
    existingPayment.setStatus(Constants.PaymentStatus.CANCELLED);
    updateById(existingPayment);
}
```

### 5.2 支付超时处理缺失

当前系统没有处理支付超时场景，待支付订单会一直占用库存。

**建议**: 添加定时任务处理超时订单
```java
@Scheduled(fixedRate = 60000) // 每分钟执行
public void handleTimeoutOrders() {
    LocalDateTime timeout = LocalDateTime.now().minusMinutes(30);
    List<Order> timeoutOrders = orderMapper.selectList(
        new LambdaQueryWrapper<Order>()
            .eq(Order::getStatus, Constants.OrderStatus.PENDING_PAYMENT)
            .lt(Order::getCreateTime, timeout)
    );
    
    for (Order order : timeoutOrders) {
        cancelOrder(order.getId());  // 自动取消并恢复库存
    }
}
```

### 5.3 销量更新时机问题

当前在支付成功时更新销量，如果后续发生退款，销量不会回滚。

**建议**: 在订单完成时更新销量，或退款时扣减销量
```java
// 在确认收货时更新销量
public void confirmReceive(Long orderId) {
    Order order = getById(orderId);
    order.setStatus(Constants.OrderStatus.COMPLETED);
    updateById(order);
    
    // 更新销量
    updateDressSales(orderId);
}
```

### 5.4 库存恢复机制不完善

当前只在取消订单时恢复库存，以下场景未处理：
- 支付超时自动取消
- 退款后恢复库存

## 6. 数据一致性保障

### 6.1 最终一致性策略

```
订单创建 (库存扣减)
    ↓
支付成功 (订单状态更新)
    ↓
订单完成 (销量更新)
```

### 6.2 补偿机制建议

对于分布式事务，建议引入消息队列进行补偿:

```java
// 订单创建成功后发送消息
rabbitTemplate.convertAndSend("order.exchange", "order.created", order);

// 库存服务消费消息扣减库存
@RabbitListener(queues = "order.queue")
public void handleOrderCreated(Order order) {
    try {
        stockService.deduct(order);
    } catch (Exception e) {
        // 库存不足，发送补偿消息回滚订单
        rabbitTemplate.convertAndSend("order.exchange", "order.cancel", order);
    }
}
```
