# 智能推荐算法代码逻辑分析

## 1. 方法定位

- **文件位置**: `backend/src/main/java/com/dress/rental/service/impl/DressServiceImpl.java`
- **方法签名**: `getRecommend(Long userId, Integer limit)`
- **调用入口**: `DressController.recommend()` -> `DressService.getRecommend()`

## 2. 算法工作原理

### 2.1 整体流程

```
┌─────────────────────────────────────────────────────────────────┐
│                     getRecommend 流程图                          │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  1. 判断用户是否登录                                              │
│     ├── 未登录 → 直接返回热门礼服 (getHotDress)                    │
│     └── 已登录 → 执行智能推荐算法                                  │
│                                                                 │
│  2. 收集用户偏好数据（三个维度）                                   │
│     ├── 维度1: 用户收藏偏好 (权重最高)                             │
│     ├── 维度2: 用户购买历史                                       │
│     └── 维度3: 浏览历史 (Redis记录)                               │
│                                                                 │
│  3. 基于分类偏好进行推荐                                          │
│     └── 根据收集的分类ID，查询同类别的热门礼服                      │
│                                                                 │
│  4. 兜底策略                                                      │
│     └── 数据不足时返回热门礼服                                    │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

### 2.2 代码详解

```java
@Override
public List<Dress> getRecommend(Long userId, Integer limit) {
    int finalLimit = limit != null ? limit : 10;

    // 未登录用户直接返回热门
    if (userId == null) {
        return getHotDress(finalLimit);
    }

    // 使用 LinkedHashSet 保持插入顺序（权重优先级）
    Set<Long> categoryIds = new LinkedHashSet<>();
    Set<Long> excludeDressIds = new HashSet<>();

    // ========== 维度1：用户收藏偏好（权重最高）==========
    List<Favorite> favorites = favoriteMapper.selectList(
        new LambdaQueryWrapper<Favorite>()
            .eq(Favorite::getUserId, userId)
            .orderByDesc(Favorite::getCreateTime)
            .last("LIMIT 20")  // 只取最近20条
    );
    if (!favorites.isEmpty()) {
        // 提取收藏礼服的分类ID
        favDresses.stream()
            .map(Dress::getCategoryId)
            .filter(Objects::nonNull)
            .forEach(categoryIds::add);
    }

    // ========== 维度2：用户购买历史 ==========
    List<Long> userOrderIds = orderMapper.selectList(...)
        .stream().map(Order::getId).collect(Collectors.toList());
    
    List<OrderItem> purchasedItems = orderItemMapper.selectList(
        new LambdaQueryWrapper<OrderItem>()
            .in(OrderItem::getOrderId, userOrderIds)
            .last("LIMIT 20")
    );
    if (!purchasedItems.isEmpty()) {
        // 提取购买礼服的分类ID
        purchasedDresses.stream()
            .map(Dress::getCategoryId)
            .forEach(categoryIds::add);
    }

    // ========== 维度3：浏览历史（Redis）==========
    // 使用 SCAN 替代 KEYS 避免阻塞
    ScanOptions scanOptions = ScanOptions.scanOptions()
        .match(Constants.RedisKey.DRESS_VIEW + "*")
        .count(100)
        .build();
    
    try (Cursor<String> cursor = redisTemplate.scan(scanOptions)) {
        // 收集浏览量数据
        Map<Long, Long> viewCounts = new HashMap<>();
        while (cursor.hasNext()) {
            String key = cursor.next();
            Object val = redisTemplate.opsForValue().get(key);
            if (val != null) {
                Long dressId = Long.parseLong(
                    key.replace(Constants.RedisKey.DRESS_VIEW, "")
                );
                viewCounts.put(dressId, Long.parseLong(val.toString()));
            }
        }
        // 取浏览量Top 10
        List<Long> topViewedIds = viewCounts.entrySet().stream()
            .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
            .limit(10)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
    }

    // ========== 推荐生成 ==========
    if (!categoryIds.isEmpty()) {
        for (Long categoryId : categoryIds) {
            List<Dress> dresses = dressMapper.selectByCategoryId(categoryId, finalLimit);
            // 排除已购买/已收藏的礼服
            for (Dress d : dresses) {
                if (!excludeDressIds.contains(d.getId())) {
                    recommended.add(d);
                }
            }
            if (recommended.size() >= finalLimit) break;
        }
    }

    // 兜底策略
    return getHotDress(finalLimit);
}
```

## 3. 数据维度与权重分配

| 维度 | 数据来源 | 权重 | 说明 |
|------|----------|------|------|
| 收藏偏好 | `favorite` 表 | 最高 | 使用 `LinkedHashSet` 最先插入，优先级最高 |
| 购买历史 | `order` + `order_item` 表 | 中 | 已支付/已发货/已收货/已完成订单 |
| 浏览历史 | Redis `dress:view:*` | 最低 | 按浏览量排序取Top 10 |

### 3.1 权重实现方式

通过 `LinkedHashSet` 的插入顺序隐式实现权重：

```java
Set<Long> categoryIds = new LinkedHashSet<>();

// 1. 先插入收藏的分类（权重最高）
favDresses.forEach(d -> categoryIds.add(d.getCategoryId()));

// 2. 再插入购买的分类（权重次之）
purchasedDresses.forEach(d -> categoryIds.add(d.getCategoryId()));

// 3. 最后插入浏览的分类（权重最低）
viewedDresses.forEach(d -> categoryIds.add(d.getCategoryId()));
```

## 4. 潜在性能问题

### 4.1 问题列表

| 问题 | 严重程度 | 位置 | 说明 |
|------|----------|------|------|
| N+1 查询问题 | 高 | 收藏/购买维度 | 先查ID列表，再循环查详情 |
| Redis SCAN 全表扫描 | 中 | 浏览历史维度 | 每次扫描所有 `dress:view:*` key |
| 内存占用 | 中 | 浏览历史统计 | 大量浏览数据时 Map 占用内存 |
| 无缓存机制 | 高 | 整体 | 每次请求都重新计算 |

### 4.2 详细分析

#### 问题1：N+1 查询

```java
// 当前实现：先查收藏列表
List<Favorite> favorites = favoriteMapper.selectList(...);

// 再循环查询每个礼服详情（N次查询）
List<Long> favDressIds = favorites.stream()
    .map(Favorite::getDressId)
    .collect(Collectors.toList());
List<Dress> favDresses = listByIds(favDressIds);  // 这里会生成 IN 查询
```

**优化建议**: 使用 JOIN 查询一次性获取数据

#### 问题2：Redis SCAN 扫描

```java
// 每次推荐都扫描所有浏览记录
ScanOptions scanOptions = ScanOptions.scanOptions()
    .match(Constants.RedisKey.DRESS_VIEW + "*")  // 匹配所有浏览key
    .count(100)
    .build();
```

**问题**: 当礼服数量达到万级时，SCAN 操作会遍历大量 key。

**优化建议**: 
- 使用 Sorted Set 存储全局热门
- 或为用户单独维护浏览历史 `dress:view:user:{userId}:{dressId}`

#### 问题3：无缓存机制

```java
// 每次请求都重新计算推荐
@GetMapping("/recommend")
public Result<List<Dress>> recommend(@RequestParam(defaultValue = "10") Integer limit) {
    Long userId = UserContext.getUserId();
    return Result.success(dressService.getRecommend(userId, limit));  // 无缓存
}
```

**优化建议**: 添加 Redis 缓存，设置合理的过期时间

```java
@Cacheable(value = "recommend", key = "#userId + ':' + #limit")
public List<Dress> getRecommend(Long userId, Integer limit) {
    // ...
}
```

## 5. 设计缺陷

### 5.1 浏览历史维度缺陷

当前实现读取的是**全局浏览量**，而非**当前用户的浏览历史**：

```java
// 问题：读取的是所有用户的浏览数据，不是当前用户的
ScanOptions.scanOptions()
    .match(Constants.RedisKey.DRESS_VIEW + "*")  // dress:view:{dressId}
```

**建议**: 改为记录用户个人的浏览历史
```
Key: dress:view:user:{userId}:{dressId}
或
Key: dress:user_history:{userId}  (使用 ZSet 记录浏览时间和次数)
```

### 5.2 推荐结果去重问题

```java
// 当前只排除了已购买和已收藏的礼服
if (!excludeDressIds.contains(d.getId())) {
    recommended.add(d);
}

// 但没有处理推荐结果本身的重复问题
// 如果多个分类包含同一件礼服，会重复推荐
```

**建议**: 使用 `distinct()` 去重
```java
return recommended.stream()
    .distinct()  // 需要 Dress 类重写 equals/hashCode
    .limit(finalLimit)
    .collect(Collectors.toList());
```

### 5.3 冷启动问题

新用户（无收藏、无购买、无浏览）会直接返回热门推荐，缺乏个性化引导。

## 6. 改进建议

1. **添加缓存层**: 使用 Spring Cache + Redis 缓存推荐结果
2. **优化查询**: 使用 JOIN 替代多次查询
3. **用户浏览历史**: 改为记录用户个人浏览行为
4. **推荐多样化**: 引入协同过滤或内容相似度算法
5. **A/B测试**: 支持不同推荐策略的对比测试
