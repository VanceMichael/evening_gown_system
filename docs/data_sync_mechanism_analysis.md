# 数据同步机制代码逻辑分析

## 1. 整体架构概览

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                           数据同步架构图                                      │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│   ┌─────────────┐         HTTP/REST         ┌─────────────────────┐        │
│   │  Frontend   │ <-----------------------> │  Backend (Spring)   │        │
│   │  (Vue3)     │       Axios/Fetch         │  - Controller       │        │
│   └─────────────┘                           │  - Service          │        │
│                                             │  - Mapper           │        │
│                                             └──────────┬──────────┘        │
│                                                        │                    │
│                                                        ↓                    │
│                                             ┌─────────────────────┐        │
│                                             │    MySQL (主数据)    │        │
│                                             │  - 订单、用户、商品   │        │
│                                             └──────────┬──────────┘        │
│                                                        │                    │
│                                             ┌──────────▼──────────┐        │
│                                             │     Redis (缓存)    │        │
│                                             │  - Token、浏览量     │        │
│                                             │  - 热点数据          │        │
│                                             └─────────────────────┘        │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

## 2. 前后端数据同步机制

### 2.1 API 通信层

**前端请求封装**: `frontend-user/src/api/request.js`

```javascript
// Axios 实例配置
const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 10000
})

// 请求拦截器 - 添加 Token
request.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截器 - 统一错误处理
request.interceptors.response.use(
  response => response.data,
  error => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)
```

**后端响应统一封装**: `Result.java`

```java
@Data
public class Result<T> {
    private Integer code;      // 200=成功, 其他=错误
    private String message;
    private T data;
    private Long timestamp;
    
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setData(data);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }
}
```

### 2.2 数据同步场景

| 场景 | 前端操作 | 后端接口 | 数据流向 |
|------|----------|----------|----------|
| 用户登录 | `login()` | `POST /auth/login` | 后端生成 Token → 前端存储 |
| 获取用户信息 | `getUserInfo()` | `GET /auth/info` | 后端查询 → 前端 Pinia Store |
| 商品列表 | `getDressList()` | `GET /dress/list` | 后端分页查询 → 前端展示 |
| 创建订单 | `createOrder()` | `POST /order` | 前端表单 → 后端写入 MySQL |
| 支付状态 | `getPaymentStatus()` | `GET /payment/{orderNo}/status` | 后端查询 → 前端轮询 |

### 2.3 状态管理

**前端 Pinia Store**: `frontend-user/src/stores/cart.js`

```javascript
export const useCartStore = defineStore('cart', {
  state: () => ({
    items: [],           // 购物车项
    selectedItems: [],   // 选中项（计算属性）
  }),
  
  actions: {
    async fetchCart() {
      const res = await getCart()
      this.items = res.data.items || []
    },
    
    async addToCart(item) {
      await addToCartAPI(item)
      await this.fetchCart()  // 添加后重新拉取全量数据
    }
  }
})
```

## 3. Redis-MySQL 数据同步机制

### 3.1 Redis 使用场景

| 数据类型 | Redis Key 模式 | 用途 | 过期时间 |
|----------|----------------|------|----------|
| 用户 Token | `user:token:{userId}` | 认证状态 | 7天 |
| 用户信息 | `user:info:{userId}` | 快速获取用户信息 | 30分钟 |
| 浏览量 | `dress:view:{dressId}` | 统计礼服浏览次数 | 7天 |
| Token 黑名单 | `token:blacklist:{token}` | 登出令牌失效 | Token 剩余有效期 |

### 3.2 Token 管理同步

**登录时写入**:
```java
// AuthServiceImpl.login()
String token = jwtUtil.generateToken(user);
redisTemplate.opsForValue().set(
    Constants.RedisKey.USER_TOKEN + user.getId(),
    token,
    7,
    TimeUnit.DAYS
);
```

**登出时加入黑名单**:
```java
// AuthServiceImpl.logout()
long expiration = jwtUtil.getExpirationDateFromToken(token).getTime();
long now = System.currentTimeMillis();
long ttl = Math.max(0, expiration - now);

redisTemplate.opsForValue().set(
    Constants.RedisKey.TOKEN_BLACKLIST + token,
    "1",
    ttl,
    TimeUnit.MILLISECONDS
);
```

**拦截器验证**:
```java
// AuthInterceptor.preHandle()
try {
    Boolean isBlacklisted = redisTemplate.hasKey(
        Constants.RedisKey.TOKEN_BLACKLIST + token
    );
    if (Boolean.TRUE.equals(isBlacklisted)) {
        throw new BusinessException(401, "登录凭证已失效");
    }
} catch (Exception e) {
    log.warn("Redis 不可用，跳过 Token 黑名单检查");
}
```

### 3.3 浏览量统计

**写入 Redis** (异步，不影响主流程):
```java
// DressServiceImpl.getDetail()
try {
    String key = Constants.RedisKey.DRESS_VIEW + id;
    redisTemplate.opsForValue().increment(key);
    redisTemplate.expire(key, 7, TimeUnit.DAYS);
} catch (Exception e) {
    log.warn("Redis 不可用，跳过浏览量记录");
}
```

**读取用于推荐**:
```java
// DressServiceImpl.getRecommend()
ScanOptions scanOptions = ScanOptions.scanOptions()
    .match(Constants.RedisKey.DRESS_VIEW + "*")
    .count(100)
    .build();

try (Cursor<String> cursor = redisTemplate.scan(scanOptions)) {
    while (cursor.hasNext()) {
        String key = cursor.next();
        Object val = redisTemplate.opsForValue().get(key);
        // 统计浏览量...
    }
}
```

## 4. 数据一致性分析

### 4.1 一致性问题场景

| 场景 | 问题描述 | 严重程度 |
|------|----------|----------|
| Redis 故障 | 浏览量丢失、Token 验证跳过 | 中 |
| 订单取消库存恢复 | 已扣减的库存未及时恢复 | 高 |
| 支付回调重复 | 销量重复增加 | 中 |
| 缓存与数据库不一致 | 商品信息更新后缓存未刷新 | 低 |

### 4.2 浏览量数据不一致

**问题**: Redis 浏览量与 MySQL `dress.sales` 是独立的统计维度

```
Redis: dress:view:{id}  - 记录浏览次数（7天过期）
MySQL: dress.sales      - 记录实际销量
```

**潜在问题**:
- Redis 数据过期后，热门推荐可能不准确
- 浏览量与销量没有关联，无法反映真实热度

**改进建议**:
```java
// 定期将 Redis 浏览量同步到 MySQL
@Scheduled(cron = "0 0 2 * * ?") // 每天凌晨2点
public void syncViewCountToMySQL()