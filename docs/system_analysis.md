# 礼服订购系统核心流程分析

## 1. 智能推荐算法分析

### 方法位置
- **服务接口**: `com.dress.rental.service.DressService#getRecommend`
- **实现类**: `com.dress.rental.service.impl.DressServiceImpl`
- **控制器**: `com.dress.rental.controller.DressController`

### 工作原理

`getRecommend` 方法（第185-298行）采用**基于用户行为的多维度协同过滤推荐算法**，具体流程：

1. **未登录用户**: 直接返回热门礼服（第188-191行）
2. **登录用户**: 收集以下三个维度的用户行为数据来计算推荐

### 数据维度及权重分配

**权重优先级**: 收藏 > 购买历史 > 浏览历史（隐含的权重顺序，数据按此顺序收集）

| 维度 | 代码位置 | 实现逻辑 | 权重 |
|------|----------|----------|------|
| **用户收藏偏好** | 第197-212行 | 查询用户最近收藏的20件礼服，提取其分类ID，加入分类偏好集合 | 最高 |
| **用户购买历史** | 第214-236行 | 查询用户所有有效订单（状态1-4）的订单项，提取礼服分类ID加入偏好集合 | 中等 |
| **浏览历史** | 第238-271行 | Redis SCAN 遍历浏览量key，取TOP10浏览礼服的分类加入偏好集合 | 较低 |

### 推荐生成逻辑
1. 遍历分类偏好集合，按顺序查询各分类下的礼服（第273-294行）
2. **去重排除**: 排除用户已收藏/已购买的礼服（`excludeDressIds`）
3. 数量不足时用**热门礼服兜底**（第297行）

### 潜在性能问题及缺陷

| 问题 | 位置 | 影响 | 建议 |
|------|------|------|------|
| **Redis SCAN 性能隐患** | 第239-271行 | 每次推荐都 SCAN 整个Redis，key数量大时严重阻塞 | 改成定时任务预计算/浏览时写入用户维度SortedSet/限制SCAN次数 |
| **权重隐式无精细化控制** | 第197-271行 | 分类顺序影响推荐，但相同分类内礼服无评分排序 | 增加加权算法：收藏类礼服\*3 + 购买类\*2 + 浏览类\*1 |
| **数据库N+1查询** | 第276-287行 | 每个分类都单独执行一次`selectByCategoryId`查询 | IN语句批量查询/分类表关联查询 |
| **冷启动问题** | 第296-297行 | 新用户无行为数据时只能看热门礼服，个性化不足 | 增加基于礼服属性的内容推荐/新人标签定向推荐 |
| **推荐结果多样性不足** | 第289-293行 | 完全按用户历史行为推荐，容易造成信息茧房 | 加入10%-20%的随机探索性推荐 |

---

## 2. 支付结算流程分析

### 完整链路调用栈

**前端发起** → `frontend-user/src/api/index.js` → **后端链路**:

```
1. OrderController.createOrder(OrderDTO)
   └── OrderServiceImpl.createOrder() 【事务1】
       ├── 校验：租赁时间、礼服存在性/状态、尺码库存（第85-134行）
       ├── 计算价格：区分租赁/购买类型（第136-149行）
       ├── 生成订单号+保存订单=Order（第101-153行）
       ├── 遍历商品：保存订单项OrderItem（第156-182行）
       └── 扣减库存：尺码库存 + 礼服总库存（第184-195行）

2. PaymentController.createPayment(orderNo, paymentMethod)
   └── PaymentServiceImpl.createPayment() 【无事务】
       ├── 校验：订单存在+状态必须是"待支付"（第44-52行）
       ├── 检查已有待支付记录（第55-57行）
       ├── 保存Payment记录，status=PENDING（第59-67行）
       └── 返回模拟支付二维码信息（第69-81行）

3. PaymentController.callback(paymentNo, success)
   └── PaymentServiceImpl.handleCallback() 【事务2】
       ├── 校验：支付记录存在+状态必须是PENDING（第88-98行）
       ├── 支付成功分支：
       │   ├── Payment状态→SUCCESS，记录支付时间
       │   ├── Order状态→PAID，更新支付金额/时间
       │   └── 累加各礼服销量sales字段
       └── 支付失败分支：Payment状态→FAILED（第126-127行）
```

### 数据流转过程

| 阶段 | 数据流向 | 关键数据 |
|------|----------|----------|
| **订单创建** | OrderDTO → Order表 → OrderItem表 → DressSize/Dress表 | orderNo, totalAmount, stock扣减 |
| **支付发起** | orderNo/paymentMethod → Payment表 | paymentNo, amount, status=0 |
| **支付回调** | paymentNo/success → 更新Payment(status=1/2) → 更新Order(status=1) → 更新Dress(sales++) | paymentTime, paidAmount, 状态跃迁 |

### 事务保证机制

| 方法 | 事务注解 | 特点 |
|------|----------|------|
| `createOrder` | `@Transactional(rollbackFor = Exception.class)` | 库存扣减与订单创建**原子性**，任何异常全回滚 |
| `cancelOrder` | 同上 | 订单取消与**库存恢复**原子性 |
| `handleCallback` | 同上 | 支付状态、订单状态、销量更新**三者同进同退** |

**问题**: `createPayment` 方法**无事务保护**（第44行），高并发下可能重复创建支付记录。

### 并发安全隐患分析

| 隐患点 | 位置 | 问题场景 | 后果 |
|--------|------|----------|------|
| **库存扣减非原子操作** | `OrderServiceImpl:185-195` | `SELECT`查库存 → `SET stock = stock - n` UPDATE，两人同时下单 **超卖** |
| **支付记录重复创建** | `PaymentServiceImpl:55-67` | 先查是否有待支付，再INSERT（非原子），重复支付请求 → **重复支付记录** |
| **重复支付回调** | `handleCallback:88-98` | 重复回调只做status校验（第95-98行），但多实例部署时Redis锁 → **订单状态/重复增加销量** |
| **礼服总库存同步问题** | `OrderServiceImpl:193-195` | 尺码库存扣减后再单独UPDATE总stock字段 → 异常中断后**两者不一致** |

---

## 3. 数据同步机制分析

### 一、Redis ↔ MySQL 数据同步

系统中Redis的使用场景：

| 数据类型 | Redis操作 | MySQL操作 | 一致性策略 | 代码位置 |
|----------|-----------|-----------|-----------|----------|
| **礼服浏览量** | `redisTemplate.opsForValue().increment(key)` | **无同步** | Redis-only，7天过期 | `DressServiceImpl:77-83` |
| **Token黑名单** | logout时写入Redis（24h过期） | **无MySQL存储** | 仅在Redis中 | `AuthController:64-66` |
| **推荐浏览历史** | SCAN遍历浏览量key | 无MySQL备份 | Redis宕机数据丢失 | `DressServiceImpl:239-271` |

#### 数据一致性缺陷

| 风险点 | 场景说明 | 数据丢失/不一致后果 |
|--------|----------|-------------------|
| **浏览量数据仅存Redis** | 仅在getDetail时累加浏览量（第79行），**从未持久化到MySQL** | Redis重启 → 所有浏览历史清零 → 推荐算法基于空数据 → 推荐结果失真 |
| **Token黑名单无降级** | Redis不可用时跳过黑名单检查（`AuthInterceptor:76-78`） | 用户已注销token仍能访问 → **安全漏洞** |
| **无主动同步策略** | Redis与MySQL间无MQ/订阅/定时同步机制 → 最终一致性依赖代码路径 | 代码路径漏写 → 数据永久不一致 |

### 二、前后端数据同步机制

| 同步方式 | 实现策略 | 问题场景 |
|----------|----------|----------|
| **拉模式** | 页面切换/列表刷新调用接口 | 支付状态更新不及时 → 用户需手动刷新订单页才能看到"已支付" |
| **无Push机制** | 系统无WebSocket/SSE长连接 | 订单状态变更（发货/退款等）前端无通知 → 用户体验差 |
| **乐观锁缺失** | 所有更新操作**无版本号/时间戳校验** | 并发编辑场景 → **更新丢失** |

### 可能出现数据不一致的场景

| 场景 | 概率 | 影响 |
|------|------|------|
| **Redis异常宕机** | 中 | 浏览量丢失 → 用户行为画像重置；Token黑名单失效 → 安全问题 |
| **支付回调重复调用** | 中 | 幂等性仅靠状态字段判断 → 极端情况下多实例并发处理 → 状态跃迁正确但sales可能重复累加 |
| **库存扣减分步执行** | 高并发下高 | 尺码stock - n后，更新总stock前服务OOM → DressSize.stock已扣减但 Dress.stock未变 → 两个库存字段不一致 |
| **订单取消库存恢复** | 中 | 尺码库存已恢复但总礼服stock未更新 → 库存数不准，影响可用性判断 |
| **未支付订单超时** | 高 | 待支付订单预扣了库存，但**无超时自动取消机制** → 用户放弃支付 → 库存永久冻结 |
| **数据更新广播缺失** | 中 | 管理员更新礼服信息 → 正在浏览该商品详情页的用户看不到变更 → 展示旧价格/库存 |

---

## 总结：系统高危BUG & 设计缺陷清单

| 优先级 | 问题类型 | 位置 | 紧急修复方案 |
|:-----:|----------|------|------------|
| ⭐⭐⭐⭐⭐ | **并发超卖** | OrderServiceImpl:185-190 | 改为 `UPDATE dress_size SET stock = stock - ? WHERE dress_id = ? AND size = ? AND stock >= ?` 原子操作 |
| ⭐⭐⭐⭐⭐ | **库存不一致** | OrderServiceImpl:193-195 | 总stock字段改为视图层计算（sum各尺码）或在同一SQL中同时更新 |
| ⭐⭐⭐⭐ | **重复支付** | PaymentServiceImpl:44-84 | `createPayment` 加事务+唯一索引（orderNo, status） |
| ⭐⭐⭐⭐ | **Redis单点故障** | DressServiceImpl/AuthInterceptor | 浏览量异步写入MySQL；Token黑名单降级到DB表查询 |
| ⭐⭐⭐ | **幂等性缺陷** | PaymentServiceImpl:88-130 | 回调接口增加分布式锁（Redisson）防并发 |
| ⭐⭐⭐ | **推荐性能** | DressServiceImpl:239-271 | SCAN变用户维度SortedSet（`ZINCRBY uid:view:history 1 dressId`） |
| ⭐⭐ | **订单冻结** | 全流程 | 增加定时任务：`update order set status = 5 where status = 0 and create_time < DATE_SUB(NOW(), INTERVAL 30 MINUTE)` |
