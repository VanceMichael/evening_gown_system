# 数据同步机制分析

## 一、Redis ↔ MySQL 数据流转

### Redis中的数据分类（基于 `Constants.RedisKey`）

| 数据类型 | Redis Key 模式 | 数据流向 | 触发时机 | 同步方式 |
|----------|----------------|----------|----------|----------|
| 用户Token | `user:token:` | Redis 只写 | 登录成功 | 只放Redis，无MySQL持久化 |
| 用户信息 | `user:info:` | 未实际使用 | - | - |
| **礼服浏览量** | `dress:view:{dressId}` | **单向：MySQL←Redis** | 用户访问详情页 | **永久不同步！隐患** |
| 热门礼服 | `dress:hot` | 缓存 | 前端调用 | 无缓存写入（缓存策略缺失） |
| 推荐礼服 | `dress:recommend:{userId}` | 未实际使用 | - | - |
| Token黑名单 | `token:blacklist:` | Redis 只写 | 注销登录 | 黑名单机制，无DB同步 |

---

### 重点分析1：浏览量数据的**不一致陷阱**

#### 浏览量写入代码路径

**文件**: `DressServiceImpl.java:76-83`
```java
// getDetail 方法记录浏览量
try {
    String key = Constants.RedisKey.DRESS_VIEW + id;
    redisTemplate.opsForValue().increment(key);   // Redis计数器+1
    redisTemplate.expire(key, 7, TimeUnit.DAYS);   // 7天过期
} catch (Exception e) {
    log.warn("Redis不可用");
}
```

✅ **优点**："写操作"在Redis完成，毫秒级返回不阻塞用户。

❌ **问题**：
1. Redis中的浏览计数**从来没有写回 MySQL dress表**！
2. 7天过期后浏览计数**永久丢失**，无法统计历史累计
3. 推荐算法 `getRecommend()` 每次需要时扫描Redis读取当前值

**当前浏览量数据生命周期**：
```
用户访问礼服详情页 → Redis.INCR "dress:view:123" (过期7天)
    ↓ 推荐算法执行时
redisTemplate.scan("dress:view:*") → 读取当前存在的值 → 推荐计算
    ↓ 7天后Redis键过期 → 浏览数据归零 → 推荐算法看不到了
```

---

### 重点分析2：Redis与MySQL的同步策略缺失

#### 问题A：礼服变更不清理依赖数据

文件: `DressServiceImpl.java:144-161` deleteDress方法
文件: `DressServiceImpl.java:111-139` updateDress方法

```java
public void updateDress(DressDTO dto) {
    Dress dress = getById(dto.getId());
    copyProperties(dto, dress);
    updateById(dress);   // ✅ MySQL更新了
    // ⚠️ Redis里 dress:view:123 的键还在！没人维护！
    // dress表的基础信息变更了，Redis缓存键不会感知
}

public void deleteDress(Long id) {
    removeById(id);
    dressImageMapper.delete(...);
    dressSizeMapper.delete(...);
    // MySQL礼服记录删光了，但是 Redis: dres:view:{id} 键还继续存活到过期！
    log.info("删除礼服成功");
}
```

#### 问题B：礼服状态变更同步盲区

```java
// DressServiceImpl.java:163-172 updateStatus方法
public void updateStatus(Long id, Integer status) {
    Dress dress = getById(id);
    dress.setStatus(status);
    updateById(dress);  // MySQL 更新
    // Redis侧：dress:view键值不受状态影响，"已禁用"礼服浏览量继续在推荐统计生效！
    // 用户推荐的分类算法结果里可能混进已下架礼服（SQL应该过滤status=1）
}
```

---

## 二、前后端数据交互一致性

### 令牌机制：AuthInterceptor + JwtUtil

认证流程代码位置：`AuthInterceptor.java:52-78`
```
前端请求 Header → Authorization: Bearer {jwt_token}
    ↓ 拦截器
redis.hasKey("token:blacklist:" + token) ? 拦截401 : 放行
    ↓ 解析
JwtUtil.verify(token) → 拿到userId → UserContext持有 (线程本地)
```

注销登录机制：`AuthController.java:logout`
```java
redisTemplate.opsForValue().set(
    Constants.RedisKey.TOKEN_BLACKLIST + token,
    true,
    2, TimeUnit.HOURS  // 拉黑2小时后自动释放
);
```
✅ Token过期了Redis键随之过期 → 避免黑名单无限膨胀 → 内存设计合理

### 后端接口响应是"强一致拉取"

前端`request.js`发起请求→Controller查库→返回最新数据（无客户端缓存）。

如果礼服信息在支付中更新了销量`dress.sales = sales + 1`，用户再次访问详情页能读到最新值。支付成功回调：

```java
// handleCallback方法内更新销量
dress.setSales(dress.getSales() + 1);  // 从MySQL当前值+1写入
dressMapper.updateById(dress);        // MySQL直接更新
```
✅ 礼服详情页的接口：每次返回dressMapper直连查询最新数据
❌ 但是支付更新销量有**并发覆盖风险**（前文支付分析详细阐述）

---

## 可能出现数据不一致的高危场景

### 场景1：Redis挂了重启

浏览计数 `dress:view:*` 丢失！推荐算法拿不到浏览历史数据，系统行为不受影响（降级返回热门礼服），但用户个性化推荐相当于"重置清零"。

异常捕获做到了容错：
```java
catch (Exception e) {
    log.warn("Redis不可用，跳过浏览历史推荐"); // Redis挂了推荐不受阻，但是特征没了
}
```

### 场景2：礼服删除/禁用，推荐结果带脏数据

| 步骤 | 操作 | 一致性 |
|------|------|--------|
| 1 | 礼服A被 `deleteDress` / status设为0 | MySQL礼服表标记删除 |
| 2 | Redis `dress:view:{idA}` 键还活着 | **不一致开始** |
| 3 | 用户推荐算法 SCAN，还能看到这个键 | 还在统计分类 |
| 4 | selectByCategoryId查询该分类下的礼服 | SQL应该过滤 `status=1`，删除的ID不会返回（这步是对的） |
| 5 | 但是这个被删礼服对应的分类还会被推荐优先 | **浏览量贡献的分类特征延续到了不存在的商品** |

不算严重bug，推荐结果是分类维度的，不是礼服维度，但是代码语义是"伪一致性"。

### 场景3：支付更新销量竞态条件（前面已提及）

高并发下两个支付线程同时更新同一个 dressId：
1. 线程1: SELECT sales FROM dress WHERE id=1 → 100
2. 线程2: SELECT sales FROM dress WHERE id=1 → 100
3. 线程1: SET sales = 100 + 1 = 101 → UPDATE写入成功
4. 线程2: SET sales = 100 + 1 = 101 → UPDATE写回成功
5. MySQL 最终：101 ✗ 应该是 102

修复方案应该在MyBatis mapper写原子更新：
```xml
<update id="incrementSales">
    UPDATE dress SET sales = sales + 1 WHERE id = #{dressId}
</update>
```
