# 支付结算流程分析

## 整体链路概览

```
用户前端点击支付
    ↓
frontend-user/src/api/index.js: createPayment()
    ↓
PaymentController.create() : /api/payment/create  (POST)
    ↓
PaymentServiceImpl.createPayment() 「创建支付记录」
    ↓ 「等待支付回调触发」
PaymentController.callback() : /api/payment/callback (AdminOnly)
    ↓
PaymentServiceImpl.handleCallback() @Transactional
    ↳ 支付成功: 更新 Payment状态→SUCCESS + 更新Order状态→PAID + 更新Dress销量+1
    ↳ 支付失败: 更新 Payment状态→FAILED
```

---

## 1. 创建支付记录阶段

### 入口方法位置
**Controller**: `backend/src/main/java/com/dress/rental/controller/PaymentController.java:28`
**Service**: `backend/src/main/java/com/dress/rental/service/impl/PaymentServiceImpl.java:44-84`

### 数据流转：createPayment 方法

```java
public Map<String, Object> createPayment(String orderNo, Integer paymentMethod) {
    // 1. 查询订单（校验存在性+状态）
    Order order = orderMapper.selectOne(new LambdaQueryWrapper<Order>()
            .eq(Order::getOrderNo, orderNo));
    
    // 2. 校验：订单必须是 PENDING_PAYMENT(0?) 状态
    if (order.getStatus() != Constants.OrderStatus.PENDING_PAYMENT) {
        throw new BusinessException("订单状态异常");
    }
    
    // 3. 问题：这里查询了 existingPayment 但是 **没有使用校验结果**！
    Payment existingPayment = getOne(new LambdaQueryWrapper<Payment>()
            .eq(Payment::getOrderNo, orderNo)
            .eq(Payment::getStatus, Constants.PaymentStatus.PENDING));
    // existingPayment 查询了但完全没有判断，直接创建新支付 → 同一订单多支付记录风险！
    
    // 4. 创建新支付记录（无论 existingPayment 是否存在）
    Payment payment = new Payment();
    payment.setOrderId(order.getId());
    payment.setOrderNo(orderNo);
    payment.setPaymentNo(generatePaymentNo());  // PAY + timestamp + uuid substring
    payment.setAmount(order.getTotalAmount());
    payment.setPaymentMethod(paymentMethod);
    payment.setStatus(Constants.PaymentStatus.PENDING);
    save(payment);  // 直接插入
    
    return map with qrCode etc.
}
```

---

## 2. 支付回调处理阶段

### 入口方法位置
**Controller**: `backend/src/main/java/com/dress/rental/controller/PaymentController.java:35-41`
**Service**: `backend/src/main/java/com/dress/rental/service/impl/PaymentServiceImpl.java:86-130`

### 方法签名：**加了事务注解**
```java
@Override
@Transactional(rollbackFor = Exception.class)  // 事务保障
public void handleCallback(String paymentNo, boolean success)
```

### 支付成功数据流转

| 步骤 | 操作 | 数据表/存储 | 关键数据变更 |
|------|------|-------------|--------------|
| 1 | 查询支付记录 | `payment` 表 | 校验状态必须是 `PENDING` |
| 2 | 更新支付记录 | `payment` 表 | `status` = `SUCCESS` + 设置 `payment_time` |
| 3 | **更新订单状态** | `order` 表 | `status` = `PAID`(1?) + 设置 `paid_amount` 和 `payment_time` |
| 4 | **更新礼服销量** | `dress` 表 | 遍历 order_item → 每个 `dress.sales = sales + 1` |

### 代码级事务保障

```java
if (success) {
    payment.setStatus(Constants.PaymentStatus.SUCCESS);
    payment.setPaymentTime(now);
    updateById(payment);  // ✅ DB操作1
    
    Order order = orderMapper.selectById(payment.getOrderId());
    order.setStatus(Constants.OrderStatus.PAID);
    order.setPaidAmount(payment.getAmount());
    order.setPaymentTime(now);
    orderMapper.updateById(order);  // ✅ DB操作2
    
    // 更新销量：循环更新
    List<OrderItem> items = orderItemMapper.selectList(...);
    for (OrderItem item : items) {
        Dress dress = dressMapper.selectById(item.getDressId());
        dress.setSales(dress.getSales() + 1);  // ⚠️ 并发隐患
        dressMapper.updateById(dress);  // ✅ DB操作N
    }
    // @Transactional 保障：任一异常回滚全部
}
```

---

## 并发安全问题分析

### 问题1: 同一订单重复创建支付（createPayment 中）
```java
// 代码第55-57行查询了 existingPayment
Payment existingPayment = getOne(...)
// **但是后面完全没有判断直接save！**第67行
save(payment);
```
**风险**: 同一订单快速点击支付可能创建多条 `PENDING` 支付记录，后续哪条成功覆盖不明确。

### 问题2: 礼服销量更新竞态条件
```java
dress.setSales(dress.getSales() + 1);
// ↓ 这个间隙，其他线程修改了值，最后更新会覆写 ↓
dressMapper.updateById(dress);
```
**问题**: 两个线程同时读 `sales = 100`，各自加1后变成101写入，正确结果应该是102。
**隐患场景**: 两个相同礼服的订单同时支付成功，销量少算。
**解决方案**:
```sql
-- 应该用SQL原子操作而非Java内存值：
UPDATE dress SET sales = sales + 1 WHERE id = ?
```
这是 MyBatis-Plus `updateById` 实体 setter 方式的常见坑。

### 问题3: 回调接口的幂等性校验
```java
// 第95-98行幂等性校验 OK:
if (payment.getStatus() != Constants.PaymentStatus.PENDING) {
    log.warn("支付记录状态已变更: paymentNo={}", paymentNo);
    return;  // 重复回调直接返回
}
```
✅ 幂等性保障存在，重复触发回调不会重复处理。

### 问题4: 回调控制器加了 `@AdminOnly` 注解
第三方支付平台的回调怎么会"以管理员身份"调用？回调请求来源是支付网关不是后台管理员。
**影响**: 真实生产环境第三方回调接口 `/api/payment/callback` 会被 `AdminCheckAspect` 拦截403。

---

## 事务边界分析

`@Transactional(rollbackFor = Exception.class)` 注解在 `handleCallback` 是正确的。
**事务包含以下全部变更**：
1. `payment` 表支付状态和时间
2. `order` 表订单支付相关字段
3. 多个 `dress` 记录的 `sales` 字段增量

任一异常都会触发回滚，但**销量更新竞态问题不在事务防护范畴**（事务解决的是原子性不是可见性问题）。
