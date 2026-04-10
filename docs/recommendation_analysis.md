# 智能推荐算法分析

## 核心方法位置

**文件路径**: `backend/src/main/java/com/dress/rental/service/impl/DressServiceImpl.java:185-298`
**方法名**: `public List<Dress> getRecommend(Long userId, Integer limit)`

## 算法工作流程

### 1. 未登录用户处理
- 当 `userId == null` 时，直接返回热门礼服（调用 `getHotDress(finalLimit)`）

### 2. 多维度数据收集（登录用户）

#### 维度1: 用户收藏偏好（代码第197-212行）
```java
List<Favorite> favorites = favoriteMapper.selectList(new LambdaQueryWrapper<Favorite>()
        .eq(Favorite::getUserId, userId)
        .orderByDesc(Favorite::getCreateTime)
        .last("LIMIT 20"));
```
- 数据来源: `favorite` 表（用户收藏记录）
- 最多取20条最近收藏记录
- 收集用户收藏的礼服对应的分类ID
- 这应该是权重最高的维度（代码顺序优先处理）

#### 维度2: 用户购买历史（代码第214-236行）
```java
List<Long> userOrderIds = orderMapper.selectList(
        new LambdaQueryWrapper<Order>()
                .select(Order::getId)
                .eq(Order::getUserId, userId)
                .in(Order::getStatus, Arrays.asList(1, 2, 3, 4))
).stream().map(Order::getId).collect(Collectors.toList());
```
- 数据来源: `order` 表和 `order_item` 表
- 取状态为 1-4 的订单（已支付/完成状态）
- 收集已购买礼服对应的分类ID

#### 维度3: 浏览历史（Redis存储，代码第238-271行）
```java
ScanOptions scanOptions = ScanOptions.scanOptions()
        .match(Constants.RedisKey.DRESS_VIEW + "*")
        .count(100)
        .build();
try (Cursor<String> cursor = redisTemplate.scan(scanOptions)) {
```
- 数据来源: Redis（键格式 `Constants.RedisKey.DRESS_VIEW + dressId`）
- 使用 `SCAN` 命令而非 `KEYS`（避免阻塞Redis）
- 按浏览量排序取前10名礼服的分类ID

## 权重分配机制

**隐式权重分配（基于顺序优先级）**:

| 维度 | 数据源 | 隐式权重 | 说明 |
|------|--------|----------|------|
| 用户收藏 | MySQL | 最高 | 最先加入 `categoryIds` 集合 |
| 购买历史 | MySQL | 中等 | 中间加入集合 |
| 浏览历史 | Redis | 最低 | 最后加入集合 |

推荐时按分类顺序遍历，先出现的分类ID其礼服排在前面，实现权重的顺序优先级。

## 推荐结果生成

```java
for (Long categoryId : categoryIds) {
    List<Dress> dresses = dressMapper.selectByCategoryId(categoryId, finalLimit);
    for (Dress d : dresses) {
        if (!excludeDressIds.contains(d.getId())) { // 排除已购买/收藏的礼服
            recommended.add(d);
        }
    }
    if (recommended.size() >= finalLimit) break;
}
```

## 潜在性能问题与缺陷

### 问题1: Redis SCAN 全局扫描性能问题
- **代码位置**: 第245-254行
- **问题**: 扫描整个Redis匹配 `DRESS_VIEW_*` 键，但**没有区分用户**！所有用户共享同一个全局浏览量统计
- **影响**: 用户A的推荐会受到用户B浏览的影响，浏览数据"串味"
- **严重程度**: 高（算法逻辑错误 + 性能隐患）

### 问题2: 潜在的N+1查询问题
```java
// favDressIds 可能有20个ID，listByIds 是批量查询没问题
List<Dress> favDresses = listByIds(favDressIds);

// 但随后:
favDresses.stream().map(Dress::getCategoryId).forEach(categoryIds::add);
// categoryIds 没有去重，for循环中可能重复查询同一个分类
for (Long categoryId : categoryIds) {
    List<Dress> dresses = dressMapper.selectByCategoryId(categoryId, finalLimit); // 可能重复查询
}
```
- **问题**: 重复分类ID导致数据库重复查询

### 问题3: 权重设计过于简单
- 只是顺序优先，没有加权分数计算
- 没有考虑频次因素（收藏最多的分类 vs 只收藏一次的分类）

### 问题4: 缺少熔断/降级
- Redis异常只做了catch warn日志，没有其他备用统计途径
