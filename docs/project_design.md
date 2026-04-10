# 礼服订购系统 - 项目设计文档

## 1. 系统架构

```mermaid
flowchart TD
    subgraph 用户端
        A[用户端 Vue3] --> |HTTP/REST| G[Nginx :8082]
    end
    
    subgraph 管理后台
        B[管理后台 Vue3] --> |HTTP/REST| F[Nginx :8081]
    end
    
    subgraph 后端服务
        F --> |API| C[Spring Boot :8080]
        G --> |API| C
        C --> D[(MySQL 8.0)]
        C --> E[(Redis)]
    end
    
    subgraph 核心模块
        C --> H[用户管理]
        C --> I[商品管理]
        C --> J[预约管理]
        C --> K[订单管理]
        C --> L[支付结算]
        C --> M[评价管理]
        C --> N[智能推荐]
    end
```

## 2. ER 图

```mermaid
erDiagram
    USER ||--o{ ORDER : places
    USER ||--o{ APPOINTMENT : books
    USER ||--o{ REVIEW : writes
    USER ||--o{ FAVORITE : has
    USER ||--o{ CART : has
    
    DRESS ||--o{ ORDER_ITEM : contains
    DRESS ||--o{ APPOINTMENT : includes
    DRESS ||--o{ REVIEW : receives
    DRESS ||--o{ FAVORITE : in
    DRESS ||--o{ CART_ITEM : in
    DRESS }|--|| CATEGORY : belongs
    DRESS ||--o{ DRESS_IMAGE : has
    DRESS ||--o{ DRESS_SIZE : has
    
    ORDER ||--|{ ORDER_ITEM : contains
    ORDER ||--o| PAYMENT : has
    
    CART ||--|{ CART_ITEM : contains
    
    USER {
        bigint id PK
        string username
        string password
        string nickname
        string phone
        string email
        string avatar
        int gender
        date birthday
        string address
        int role
        int status
        datetime create_time
    }
    
    CATEGORY {
        bigint id PK
        string name
        string description
        string icon
        int sort_order
        int status
    }
    
    DRESS {
        bigint id PK
        bigint category_id FK
        string name
        string description
        decimal price
        decimal rental_price
        string brand
        string color
        string material
        int stock
        int sales
        decimal rating
        int status
        datetime create_time
    }
    
    DRESS_IMAGE {
        bigint id PK
        bigint dress_id FK
        string url
        int sort_order
        int is_main
    }
    
    DRESS_SIZE {
        bigint id PK
        bigint dress_id FK
        string size
        int stock
    }
    
    ORDER {
        bigint id PK
        string order_no
        bigint user_id FK
        decimal total_amount
        decimal paid_amount
        int order_type
        int status
        string address
        string phone
        string remark
        datetime rental_start
        datetime rental_end
        datetime create_time
    }
    
    ORDER_ITEM {
        bigint id PK
        bigint order_id FK
        bigint dress_id FK
        string size
        int quantity
        decimal price
    }
    
    APPOINTMENT {
        bigint id PK
        bigint user_id FK
        bigint dress_id FK
        datetime appointment_time
        string contact_name
        string contact_phone
        string remark
        int status
        datetime create_time
    }
    
    PAYMENT {
        bigint id PK
        bigint order_id FK
        string payment_no
        decimal amount
        int payment_method
        int status
        datetime payment_time
    }
    
    REVIEW {
        bigint id PK
        bigint user_id FK
        bigint dress_id FK
        bigint order_id FK
        int rating
        string content
        string images
        int status
        datetime create_time
    }
    
    FAVORITE {
        bigint id PK
        bigint user_id FK
        bigint dress_id FK
        datetime create_time
    }
    
    CART {
        bigint id PK
        bigint user_id FK
        datetime create_time
    }
    
    CART_ITEM {
        bigint id PK
        bigint cart_id FK
        bigint dress_id FK
        string size
        int quantity
    }
    
    OPERATION_LOG {
        bigint id PK
        bigint user_id FK
        string module
        string operation
        string method
        string params
        string ip
        int status
        string error_msg
        bigint cost_time
        datetime create_time
    }
```

## 3. 接口清单

### 3.1 认证模块 (AuthController)
| 方法 | 路径 | 描述 |
|------|------|------|
| POST | /api/auth/login | 用户登录 |
| POST | /api/auth/register | 用户注册 |
| POST | /api/auth/logout | 用户登出 |
| GET | /api/auth/info | 获取当前用户信息 |
| POST | /api/auth/admin/login | 管理员登录 |

### 3.2 用户模块 (UserController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/user/list | 用户列表（分页） |
| GET | /api/user/{id} | 用户详情 |
| PUT | /api/user/{id} | 更新用户 |
| DELETE | /api/user/{id} | 删除用户 |
| PUT | /api/user/profile | 更新个人资料 |
| PUT | /api/user/password | 修改密码 |

### 3.3 分类模块 (CategoryController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/category/list | 分类列表 |
| GET | /api/category/{id} | 分类详情 |
| POST | /api/category | 创建分类 |
| PUT | /api/category/{id} | 更新分类 |
| DELETE | /api/category/{id} | 删除分类 |

### 3.4 礼服模块 (DressController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/dress/list | 礼服列表（分页） |
| GET | /api/dress/{id} | 礼服详情 |
| POST | /api/dress | 创建礼服 |
| PUT | /api/dress/{id} | 更新礼服 |
| DELETE | /api/dress/{id} | 删除礼服 |
| GET | /api/dress/recommend | 智能推荐 |
| GET | /api/dress/hot | 热门礼服 |
| GET | /api/dress/new | 新品礼服 |

### 3.5 预约模块 (AppointmentController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/appointment/list | 预约列表（分页） |
| GET | /api/appointment/{id} | 预约详情 |
| POST | /api/appointment | 创建预约 |
| PUT | /api/appointment/{id}/status | 更新预约状态 |
| DELETE | /api/appointment/{id} | 取消预约 |
| GET | /api/appointment/my | 我的预约 |

### 3.6 购物车模块 (CartController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/cart | 获取购物车 |
| POST | /api/cart/add | 添加商品 |
| PUT | /api/cart/item/{id} | 更新数量 |
| DELETE | /api/cart/item/{id} | 删除商品 |
| DELETE | /api/cart/clear | 清空购物车 |

### 3.7 订单模块 (OrderController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/order/list | 订单列表（分页） |
| GET | /api/order/{id} | 订单详情 |
| POST | /api/order | 创建订单 |
| PUT | /api/order/{id}/status | 更新订单状态 |
| DELETE | /api/order/{id} | 取消订单 |
| GET | /api/order/my | 我的订单 |
| GET | /api/order/stats | 订单统计 |

### 3.8 支付模块 (PaymentController)
| 方法 | 路径 | 描述 |
|------|------|------|
| POST | /api/payment/create | 创建支付 |
| POST | /api/payment/callback | 支付回调 |
| GET | /api/payment/{orderNo}/status | 支付状态查询 |

### 3.9 评价模块 (ReviewController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/review/list | 评价列表（分页） |
| GET | /api/review/dress/{dressId} | 礼服评价 |
| POST | /api/review | 创建评价 |
| DELETE | /api/review/{id} | 删除评价 |
| PUT | /api/review/{id}/status | 审核评价 |

### 3.10 收藏模块 (FavoriteController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/favorite/list | 收藏列表 |
| POST | /api/favorite/{dressId} | 添加收藏 |
| DELETE | /api/favorite/{dressId} | 取消收藏 |
| GET | /api/favorite/check/{dressId} | 检查是否收藏 |

### 3.11 数据统计模块 (StatisticsController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/statistics/dashboard | 仪表盘数据 |
| GET | /api/statistics/sales | 销售统计 |
| GET | /api/statistics/orders | 订单统计 |
| GET | /api/statistics/users | 用户统计 |

### 3.12 操作日志模块 (OperationLogController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/log/list | 日志列表（分页） |
| DELETE | /api/log/clear | 清空日志 |

### 3.13 文件上传模块 (FileController)
| 方法 | 路径 | 描述 |
|------|------|------|
| POST | /api/file/upload | 文件上传 |
| POST | /api/file/uploads | 批量上传 |

## 4. UI/UX 规范

### 4.1 色彩体系
| 用途 | 色值 | 说明 |
|------|------|------|
| 主色调 | #8B5CF6 | 紫罗兰色，高端优雅 |
| 主色浅 | #A78BFA | 悬停状态 |
| 主色深 | #7C3AED | 点击状态 |
| 成功色 | #10B981 | 成功提示 |
| 警告色 | #F59E0B | 警告提示 |
| 错误色 | #EF4444 | 错误提示 |
| 文字主色 | #1F2937 | 主要文字 |
| 文字次色 | #6B7280 | 次要文字 |
| 边框色 | #E5E7EB | 边框 |
| 背景色 | #F9FAFB | 页面背景 |
| 卡片背景 | #FFFFFF | 卡片背景 |

### 4.2 字体规范
| 用途 | 字号 | 字重 |
|------|------|------|
| 大标题 | 24px | 600 |
| 标题 | 18px | 600 |
| 副标题 | 16px | 500 |
| 正文 | 14px | 400 |
| 辅助文字 | 12px | 400 |

### 4.3 间距规范
- 页面边距：24px
- 卡片间距：16px
- 元素间距：8px / 12px / 16px / 24px
- 按钮内边距：12px 24px

### 4.4 圆角规范
- 卡片圆角：12px
- 按钮圆角：8px
- 输入框圆角：8px
- 小元素圆角：4px

### 4.5 阴影规范
- 卡片阴影：0 2px 12px rgba(0, 0, 0, 0.08)
- 悬浮阴影：0 4px 16px rgba(0, 0, 0, 0.12)
- 弹窗阴影：0 8px 24px rgba(0, 0, 0, 0.16)
