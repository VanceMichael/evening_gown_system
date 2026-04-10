# 潜在 Bug 与设计缺陷汇总

## 一、推荐算法模块

### 1.1 严重缺陷

#### Bug 1: 推荐算法维度混淆

**位置**: `DressServiceImpl.getRecommend()` L238-271

**问题描述**: 推荐算法读取的是**全局热门浏览数据**，而非**当前用户的浏览历史**

```java
// 当前实现：读取全局浏览量
ScanOptions scanOptions = ScanOptions.scanOptions()
    .match(Constants.RedisKey.DRESS_VIEW + "*")  // 匹配所有礼服的浏览key
    .count(100)
    .build();
```

**影响**: 推荐结果与用户个人偏好无关，失去个性化推荐的意义

**建议修复**:
```java
// 改为记录用户个人浏览历史
// 方案1: 独立key
redisTemplate.opsForZSet().incrementScore(
    "dress:view:user:" + userId,
    dressId,
    1
);

// 方案2: Hash结构
redisTemplate.opsForHash().increment(
    "dress:view:user:" + userId,
    dressId.toString(),
    1
);
```

#### Bug 2: N+1 查询性能问题

**位置**: `DressServiceImpl.getRecommend()` L197-236

**问题描述**: 多次数据库查询，无 JOIN 优化

```java
// 查询收藏列表
List<Favorite> favorites = favoriteMapper.selectList(...);

// 循环查询每个礼服
List<Dress> favDresses = listByIds(favDressIds);

// 再次循环
favDresses.stream().map(Dress::getCategoryId)...
```

**影响**: 数据量大时性能急剧下降

**建议修复**: 使用 MyBatis-Plus 的 JOIN 查询或批量 IN 查询

### 1.2 中等缺陷

#### Bug 3: 推荐结果去重失效

**位置**: `DressServiceImpl.getRecommend()` L288-293

**问题描述**: 虽然使用了 `distinct()`，但 Dress 实体未重写 equals/hashCode

```java
return recommended.stream()
    .distinct()  // 无效！Dress未实现equals/hashCode
    .limit(finalLimit)
    .collect(Collectors.toList());
```

**建议修复**:
```java
// 在 Dress 实体类中添加
@Override
public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    Dress dress = (Dress) o;
    return Objects.equals(id, dress.id);
}

@Override
public int hashCode() {
    return Objects.hash(id);
}
```

#### Bug 4: 热门推荐无缓存

**位置**: `DressController.recommend()` L102-106

**问题描述**: 每次请求都重新计算推荐，无缓存机制

**建议修复**: 添加 Redis 缓存
```java
@Cacheable(value = "recommend", key = "#userId", unless = "#result == null")
public List<Dress> getRecommend(Long userId, Integer limit) { ... }
```

---

## 二、支付结算模块

### 2.1 高严重缺陷

#### Bug 5: 库存超卖漏洞

**位置**: `OrderServiceImpl.createOrder()` L184-196

**问题描述**: 先查询后更新，无并发控制，存在超卖风险

```java
// 非原子操作，存在并发问题
DressSize dressSize = dressSizeMapper.selectOne(...);
if (dressSize.getStock() < itemDTO.getQuantity()) {
    throw new BusinessException("库存不足");
}
dressSize.setStock(dressSize.getStock() - itemDTO.getQuantity());
dressSizeMapper.updateById(dressSize);
```

**并发场景**:
```
线程A: SELECT stock=1
线程B: SELECT stock=1
线程A: UPDATE stock=0 (成功)
线程B: UPDATE stock=-1 (超卖!)
```

**建议修复**:
```java
// 方案1: 乐观锁 (推荐)
@Update("UPDATE dress_size SET stock = stock - #{quantity} " +
        "WHERE id = #{id} AND stock >= #{quantity}")
int deductStock(@Param("id") Long id, @Param("quantity") Integer quantity);

// 方案2: 悲观锁
@Select("SELECT * FROM dress_size WHERE id = #{id} FOR UPDATE")
DressSize selectByIdForUpdate(Long id);
```

#### Bug 6: 支付回调无分布式锁

**位置**: `PaymentServiceImpl.handleCallback()` L86-130

**问题描述**: 高并发下可能重复处理支付回调

```java
// 虽然有幂等检查，但检查和更新不是原子操作
if (payment.getStatus() != Constants.PaymentStatus.PENDING) {
    return;
}
// 多个线程可能同时通过检查
payment.setStatus(Constants.PaymentStatus.SUCCESS);
updateById(payment);
```

**建议修复**:
```java
@Resource
private RedissonClient redissonClient;

@Override
@Transactional
public void handleCallback(String paymentNo, boolean success) {
    String lockKey = "payment:callback:" + paymentNo;
    RLock lock = redissonClient.getLock(lockKey);
    
    try {
        if (!lock.tryLock(5, 30, TimeUnit.SECONDS)) {
            return;
        }
        // 双重检查
        Payment payment = getOne(...);
        if (payment.getStatus() != Constants.PaymentStatus.PENDING) {
            return;
        }
        // 处理逻辑...
    } finally {
        lock.unlock();
    }
}
```

### 2.2 中等缺陷

#### Bug 7: 支付记录可重复创建

**位置**: `PaymentServiceImpl.createPayment()` L54-67

**问题描述**: 不检查是否已存在待支付记录，每次都创建新记录

```java
Payment existingPayment = getOne(...);
// 没有复用，直接创建新记录
Payment payment = new Payment();
payment.setPaymentNo(generatePaymentNo());
save(payment);
```

**影响**: 同一订单可生成多个待支付记录

**建议修复**:
```java
if (existingPayment != null) {
    return buildPaymentResult(existingPayment);
}
```

#### Bug 8: 支付超时未处理

**问题描述**: 待支付订单永久有效，超时后不会自动取消和恢复库存

**影响**: 用户下单后不支付，库存被永久占用

**建议修复**: 添加定时任务
```java
@Scheduled(fixedRate = 60000)
public void cancelTimeoutOrders() {
    LocalDateTime timeout = LocalDateTime.now().minusMinutes(30);
    List<Order> timeoutOrders = orderMapper.selectList(
        new LambdaQueryWrapper<Order>()
            .eq(Order::getStatus, Constants.OrderStatus.PENDING_PAYMENT)
            .lt(Order::getCreateTime, timeout)
    );
    
    for (Order order : timeoutOrders) {
        orderService.cancelOrder(order.getId());
    }
}
```

#### Bug 9: 支付回调权限控制错误

**位置**: `PaymentController.callback()` L34-41

**问题描述**: 支付回调使用 `@AdminOnly` 注解，真实支付网关无法调用

```java
@AdminOnly
@PostMapping("/callback")
public Result<Void> callback(@RequestBody Map<String, Object> params) {
    // 实际应该是开放接口给支付网关调用
}
```

**风险**: 当前只能通过后台管理员手动模拟支付，无法对接真实支付网关

**建议修复**:
```java
// 创建独立验签的回调接口
@PostMapping("/notify")
public Result<Void> paymentNotify(@RequestBody Map<String, String> params) {
    // 验证签名
    if (!verifySignature(params)) {
        return Result.error(400, "签名验证失败");
    }
    // 处理回调
    paymentService.handleCallback(paymentNo, success);
    return Result.success();
}
```

---

## 三、数据同步模块

### 3.1 中等缺陷

#### Bug 10: Redis 不可用时功能降级不一致

**位置**: 多处 Redis 降级处理

**问题描述**: 不同模块对 Redis 不可用的处理不一致

```java
// 浏览量记录 - 静默降级
try {
    redisTemplate.opsForValue().increment(key);
} catch (Exception e) {
    log.warn("Redis 不可用，跳过浏览量记录");  // 只记录日志
}

// Token 黑名单检查 - 静默降级
try {
    redisTemplate.hasKey(blacklistKey);
} catch (Exception e) {
    log.warn("Redis 不可用，跳过 Token 黑名单检查");  // 跳过检查
}
```

**风险**: Redis 不可用时，用户退出登录后 Token 仍然有效

**建议**: 增加告警通知，统一降级策略

#### Bug 11: 购物车数据同步问题

**位置**: `CartServiceImpl` 和前端 `cart.js`

**问题描述**: 购物车每次操作后都重新拉取全量数据

```javascript
// 前端：每次添加后重新拉取
async addToCart(item) {
    await addToCartAPI(item)
    await this.fetchCart()  // 重新拉取全量数据
}
```

**潜在问题**:
- 并发添加多个商品时可能导致数据覆盖
- 网络开销大

**建议**: 改为增量更新或使用乐观锁

#### Bug 12: 订单状态与支付状态不同步

**位置**: `OrderServiceImpl.updateStatus()` L202-226

**问题描述**: 管理员可手动修改订单状态，但支付记录不会同步更新

```java
// 管理员可直接将订单状态改为任意值
public void updateStatus(Long id, Integer status) {
    Order order = getById(id);
    order.setStatus(status);  // 无校验
    updateById(order);
}
```

**风险**: 订单状态和支付状态不一致

**建议**: 添加状态流转校验
```java
private boolean canTransition(Integer fromStatus, Integer toStatus) {
    // 定义状态流转图
    Map<Integer, Set<Integer>> transitions = new HashMap<>();
    transitions.put(0, Set.of(1, 5));   // 待支付 -> 已支付/已取消
    transitions.put(1, Set.of(2, 6));   // 已支付 -> 已发货/退款中
    // ...
    return transitions.getOrDefault(fromStatus, Set.of()).contains(toStatus);
}
```

---

## 四、其他设计缺陷

### 4.1 安全问题

#### Issue 13: 敏感信息日志泄露

**位置**: 多处日志输出

```java
log.info("创建订单: orderNo={}, userId={}", orderNo, userId);
// 未记录敏感信息，安全

log.info("用户登录: username={}, password={}", username, password);
// ❌ 密码不应该记录
```

#### Issue 14: 接口权限控制不一致

**位置**: `OrderController`

```java
@AdminOnly
@GetMapping("/list")  // 管理员专属

@GetMapping("/my")   // 普通用户接口，无注解
public Result<PageResult<Order>> myOrders(...) {
    // 只通过 Service 层 UserContext.getUserId() 过滤
}
```

**建议**: 统一权限注解风格

### 4.2 数据质量问题

#### Issue 15: 销量统计不准确

**位置**: `PaymentServiceImpl.handleCallback()` L113-122

**问题描述**: 支付成功就增加销量，退款后不回滚

```java
// 支付成功立即增加销量
dress.setSales(dress.getSales() + 1);
dressMapper.updateById(dress);

// 退款时没有扣减销量
```

**建议**: 改为确认收货时增加销量，或退款时扣减

#### Issue 16: 库存恢复不完整

**位置**: `OrderServiceImpl.cancelOrder()` L250-270

**问题描述**: 只恢复了 Dress 和 DressSize 库存，未处理销量

```java
// 恢复库存
dress.setStock(dress.getStock() + item.getQuantity());
// 但没有扣减之前增加的销量
dress.setSales(dress.getSales() - 1);  // 应该添加
```

---

## 五、问题优先级汇总

| 优先级 | Bug编号 | 问题 | 模块 |
|--------|---------|------|------|
| P0 | Bug 5 | 库存超卖 | 支付 |
| P0 | Bug 6 | 支付回调无锁 | 支付 |
| P1 | Bug 1 | 推荐维度混淆 | 推荐 |
| P1 | Bug 7 | 支付记录重复 | 支付 |
| P1 | Bug 8 | 支付超时未处理 | 支付 |
| P1 | Bug 9 | 回调权限错误 | 支付 |
| P2 | Bug 2 | N+1查询 | 推荐 |
| P2 | Bug 10 | Redis降级不一致 | 同步 |
| P2 | Bug 12 | 状态不同步 | 数据 |
| P3 | Bug 3 | 去重失效 | 推荐 |
| P3 | Bug 4 | 无缓存 | 推荐 |
| P3 | Bug 11 | 购物车同步 | 同步 |
| P3 | Bug 15 | 销量统计 | 数据 |
| P3 | Bug 16 | 库存恢复不完整 | 数据 |
