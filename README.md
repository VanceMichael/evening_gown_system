# 礼服订购系统

一个基于 Spring Boot + Vue 3 的全栈礼服订购系统，支持礼服购买、租赁、在线预约、智能推荐等功能。

## How to Run

### 使用 Docker Compose 一键启动（推荐）

```bash
# 克隆项目
git clone <repository-url>
cd label-01268

# 启动所有服务
docker-compose up -d --build

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f
```

### 本地开发环境

#### 环境要求
- Java 17+
- Node.js 18+
- MySQL 8.0+
- Redis 7+

#### 数据库配置

1. 确保本地 MySQL 运行在 3306 端口
2. 创建数据库并执行初始化脚本：
```bash
mysql -u root -p < backend/src/main/resources/db/schema.sql
```

#### 后端启动
```bash
cd backend

# 默认连接本地 MySQL (端口3306，用户root，密码需要按需修改)
# 可通过环境变量覆盖配置：
# MYSQL_PORT=3306 MYSQL_USERNAME=root MYSQL_PASSWORD=your_password

# 使用 Maven 启动（默认端口9090）
mvn spring-boot:run
```

#### 前端启动
```bash
# 管理后台（端口3000）
cd frontend-admin
npm install
npm run dev

# 用户端（端口3001）
cd frontend-user
npm install
npm run dev
```

#### 本地开发环境变量说明

后端支持以下环境变量配置：
- `SERVER_PORT`: 服务端口，默认9090
- `MYSQL_HOST`: MySQL主机，默认localhost
- `MYSQL_PORT`: MySQL端口，默认3306
- `MYSQL_DATABASE`: 数据库名，默认dress_rental
- `MYSQL_USERNAME`: 数据库用户名，默认root
- `MYSQL_PASSWORD`: 数据库密码，默认123456
- `REDIS_HOST`: Redis主机，默认localhost
- `REDIS_PORT`: Redis端口，默认6379

## Services

### Docker 环境

| 服务 | 端口 | 说明 |
|------|------|------|
| 管理后台 | 8081 | http://localhost:8081 |
| 用户端 | 8082 | http://localhost:8082 |
| 后端 API | 8080 | http://localhost:8080 |
| MySQL | 3307 | 数据库（映射到宿主机3307端口） |
| Redis | 6379 | 缓存 |

### 本地开发环境

| 服务 | 端口 | 说明 |
|------|------|------|
| 管理后台 | 3000 | http://localhost:3000 |
| 用户端 | 3001 | http://localhost:3001 |
| 后端 API | 9090 | http://localhost:9090 |
| MySQL | 3306 | 本地MySQL数据库 |
| Redis | 6379 | 本地Redis缓存 |

### 默认账号

| 账号类型 | 用户名 | 密码 | 说明 |
|---------|--------|------|------|
| 管理员 | admin | admin123 | 超级管理员，用于管理后台登录 |
| 测试用户 | user1 | admin123 | 普通用户，用于用户端登录 |

## 题目内容

为做一个Springboot架构的礼服订购系统，使用SpingBoot+MyBatis-plus技术，前端使用Vue.js，后端SpingBoot构建RESTful API，数据库使用MySQL，为我实现数据同步，用户管理，商品展示，智能推荐，在线预约，订单管理，支付结算，售后评价等功能

---

## 项目介绍

### 技术栈

**后端**
- Java 17
- Spring Boot 3.2
- MyBatis-Plus 3.5
- MySQL 8.0
- Redis 7
- JWT 认证

**前端**
- Vue 3
- Vite 5
- Element Plus
- Pinia
- Axios
- ECharts

### 功能模块

#### 管理后台
- **仪表盘**：数据概览、销售趋势、订单统计
- **用户管理**：用户列表、状态管理、信息编辑
- **分类管理**：礼服分类的增删改查
- **礼服管理**：礼服信息、图片、尺码、库存管理
- **订单管理**：订单列表、状态流转、订单详情
- **预约管理**：预约确认、完成、取消
- **评价管理**：评价审核、回复
- **操作日志**：系统操作记录

#### 用户端
- **首页**：分类展示、热门礼服、新品推荐
- **分类浏览**：按分类筛选、关键词搜索
- **礼服详情**：图片展示、尺码选择、加入购物车
- **购物车**：商品管理、数量修改、批量操作
- **下单结算**：购买/租赁、收货信息、订单提交
- **我的订单**：订单列表、订单详情、取消订单
- **在线预约**：预约试穿、查看预约
- **我的收藏**：收藏管理
- **个人中心**：资料编辑、密码修改

### 项目结构

```
label-01268/
├── README.md                 # 项目说明文档
├── docker-compose.yml        # Docker Compose 配置
├── .gitignore               # Git 忽略文件
├── docs/                    # 文档目录
│   └── project_design.md    # 项目设计文档
├── backend/                 # 后端项目
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
│       └── main/
│           ├── java/com/dress/rental/
│           │   ├── DressRentalApplication.java
│           │   ├── annotation/       # 自定义注解
│           │   ├── aspect/           # AOP 切面
│           │   ├── common/           # 通用类
│           │   ├── config/           # 配置类
│           │   ├── controller/       # 控制器
│           │   ├── dto/              # 数据传输对象
│           │   ├── entity/           # 实体类
│           │   ├── exception/        # 异常处理
│           │   ├── interceptor/      # 拦截器
│           │   ├── mapper/           # MyBatis Mapper
│           │   ├── service/          # 服务层
│           │   └── util/             # 工具类
│           └── resources/
│               ├── application.yml
│               ├── db/schema.sql     # 数据库脚本
│               └── mapper/           # Mapper XML
├── frontend-admin/          # 管理后台前端
│   ├── Dockerfile
│   ├── nginx.conf
│   ├── package.json
│   └── src/
│       ├── api/             # API 接口
│       ├── layout/          # 布局组件
│       ├── router/          # 路由配置
│       ├── stores/          # 状态管理
│       ├── styles/          # 样式文件
│       └── views/           # 页面组件
└── frontend-user/           # 用户端前端
    ├── Dockerfile
    ├── nginx.conf
    ├── package.json
    └── src/
        ├── api/             # API 接口
        ├── layout/          # 布局组件
        ├── router/          # 路由配置
        ├── stores/          # 状态管理
        ├── styles/          # 样式文件
        └── views/           # 页面组件
```

### 数据库设计

系统包含以下核心表：
- `sys_user` - 用户表
- `dress_category` - 礼服分类表
- `dress` - 礼服表
- `dress_image` - 礼服图片表
- `dress_size` - 礼服尺码表
- `dress_order` - 订单表
- `dress_order_item` - 订单项表
- `appointment` - 预约表
- `payment` - 支付表
- `review` - 评价表
- `favorite` - 收藏表
- `cart` / `cart_item` - 购物车表
- `operation_log` - 操作日志表

### API 文档

详细的 API 接口设计请参考 `docs/project_design.md`

### 开发说明

1. **全局异常处理**：统一的异常处理机制
2. **参数校验**：使用 `@Valid` 进行参数校验
3. **操作日志**：使用 AOP 记录关键操作
4. **JWT 认证**：无状态的 Token 认证
5. **智能推荐**：基于多维度用户行为的推荐算法（详见下方说明）

### 智能推荐算法

系统实现了基于多维度用户行为分析的智能推荐功能，核心逻辑位于 `DressServiceImpl.getRecommend()` 方法。

**推荐策略：**

1. **未登录用户**：直接返回按销量排序的热门礼服
2. **已登录用户**：综合以下三个维度进行个性化推荐
   - **收藏偏好（权重最高）**：分析用户最近收藏的礼服所属分类，优先推荐同类商品
   - **购买历史**：分析用户已完成订单中的商品分类偏好，推荐相似品类
   - **浏览热度**：通过 Redis 记录的礼服浏览量数据，结合热门趋势进行推荐
3. **去重过滤**：推荐结果会排除用户已收藏和已购买的商品，确保推荐内容的新鲜度
4. **兜底策略**：当用户行为数据不足时，自动降级为热门礼服推荐

**API 接口**：`GET /api/dress/recommend?limit=10`

### 数据同步机制

系统通过以下方式实现前后端及各模块间的数据一致性：

1. **浏览量实时记录**：用户查看礼服详情时，通过 Redis `INCR` 命令实时记录浏览量（key: `dress:view:{id}`，7天自动过期），Redis 不可用时不影响主流程
2. **销量自动更新**：支付成功回调时，在同一事务中更新订单状态并累加对应礼服的销量字段
3. **库存联动管理**：礼服支持按尺码管理库存，新增/编辑时自动汇总各尺码库存为总库存
4. **Token 状态同步**：JWT Token 存储于 Redis，支持登出即时失效，前端通过拦截器统一处理 401 状态
5. **事务一致性**：关键业务操作（创建订单、支付回调、礼服增删改）均使用 `@Transactional` 注解保证数据一致性

### 支付结算功能

系统实现了完整的支付结算流程，核心逻辑位于 `PaymentServiceImpl`。

**支付流程：**

1. **创建支付**（`POST /api/payment/create`）
   - 校验订单状态为"待支付"
   - 生成唯一支付单号（`PAY` + 时间戳 + UUID）
   - 创建支付记录，状态为"待支付"
   - 返回支付信息（支付单号、金额、模拟二维码链接）

2. **支付回调**（`POST /api/payment/callback`）
   - 校验支付记录存在且状态为"待支付"
   - 支付成功时：更新支付状态、记录支付时间、更新订单状态为"已支付"、累加商品销量
   - 支付失败时：更新支付状态为"失败"
   - 全程使用事务保证数据一致性

3. **查询支付状态**（`GET /api/payment/{orderNo}/status`）

**支持的支付方式：**
- 微信支付（paymentMethod=1）
- 支付宝（paymentMethod=2）
- 余额支付（paymentMethod=3）

> 注：当前版本为模拟支付实现，生产环境需对接实际支付网关（微信支付/支付宝开放平台），替换 `createPayment` 中的二维码生成逻辑和 `handleCallback` 中的签名验证逻辑。

### License

MIT License
# evening_gown_system
