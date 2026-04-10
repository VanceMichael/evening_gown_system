-- 礼服订购系统数据库初始化脚本

-- 设置字符集
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 创建数据库
CREATE DATABASE IF NOT EXISTS dress_rental DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE dress_rental;

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) COMMENT '昵称',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(255) COMMENT '头像',
    gender TINYINT DEFAULT 0 COMMENT '性别：0-未知，1-男，2-女',
    birthday DATE COMMENT '生日',
    address VARCHAR(255) COMMENT '地址',
    role TINYINT DEFAULT 0 COMMENT '角色：0-普通用户，1-管理员，2-超级管理员',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志：0-未删除，1-已删除',
    INDEX idx_username (username),
    INDEX idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 分类表
CREATE TABLE IF NOT EXISTS dress_category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '分类ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    description VARCHAR(255) COMMENT '描述',
    icon VARCHAR(255) COMMENT '图标',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='礼服分类表';

-- 礼服表
CREATE TABLE IF NOT EXISTS dress (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '礼服ID',
    category_id BIGINT COMMENT '分类ID',
    name VARCHAR(100) NOT NULL COMMENT '名称',
    description TEXT COMMENT '描述',
    price DECIMAL(10,2) NOT NULL COMMENT '购买价格',
    rental_price DECIMAL(10,2) NOT NULL COMMENT '租赁价格(每天)',
    brand VARCHAR(50) COMMENT '品牌',
    color VARCHAR(50) COMMENT '颜色',
    material VARCHAR(100) COMMENT '材质',
    main_image VARCHAR(255) COMMENT '主图',
    stock INT DEFAULT 0 COMMENT '库存',
    sales INT DEFAULT 0 COMMENT '销量',
    rating DECIMAL(2,1) DEFAULT 5.0 COMMENT '评分',
    status TINYINT DEFAULT 1 COMMENT '状态：0-下架，1-上架',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    INDEX idx_category_id (category_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='礼服表';

-- 礼服图片表
CREATE TABLE IF NOT EXISTS dress_image (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '图片ID',
    dress_id BIGINT NOT NULL COMMENT '礼服ID',
    url VARCHAR(255) NOT NULL COMMENT '图片URL',
    sort_order INT DEFAULT 0 COMMENT '排序',
    is_main TINYINT DEFAULT 0 COMMENT '是否主图：0-否，1-是',
    INDEX idx_dress_id (dress_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='礼服图片表';

-- 礼服尺码表
CREATE TABLE IF NOT EXISTS dress_size (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    dress_id BIGINT NOT NULL COMMENT '礼服ID',
    size VARCHAR(20) NOT NULL COMMENT '尺码',
    stock INT DEFAULT 0 COMMENT '库存',
    INDEX idx_dress_id (dress_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='礼服尺码表';

-- 订单表
CREATE TABLE IF NOT EXISTS dress_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单编号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '总金额',
    paid_amount DECIMAL(10,2) DEFAULT 0 COMMENT '实付金额',
    order_type TINYINT NOT NULL COMMENT '订单类型：1-购买，2-租赁',
    status TINYINT DEFAULT 0 COMMENT '订单状态',
    receiver_name VARCHAR(50) COMMENT '收货人姓名',
    receiver_phone VARCHAR(20) COMMENT '收货人电话',
    receiver_address VARCHAR(255) COMMENT '收货地址',
    remark VARCHAR(500) COMMENT '备注',
    rental_start DATETIME COMMENT '租赁开始时间',
    rental_end DATETIME COMMENT '租赁结束时间',
    payment_time DATETIME COMMENT '支付时间',
    ship_time DATETIME COMMENT '发货时间',
    receive_time DATETIME COMMENT '收货时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    INDEX idx_order_no (order_no),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 订单项表
CREATE TABLE IF NOT EXISTS dress_order_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    dress_id BIGINT NOT NULL COMMENT '礼服ID',
    dress_name VARCHAR(100) COMMENT '礼服名称',
    dress_image VARCHAR(255) COMMENT '礼服图片',
    size VARCHAR(20) COMMENT '尺码',
    quantity INT NOT NULL COMMENT '数量',
    type TINYINT NOT NULL DEFAULT 1 COMMENT '类型：1-购买，2-租赁',
    rental_days INT DEFAULT 0 COMMENT '租赁天数',
    price DECIMAL(10,2) NOT NULL COMMENT '单价',
    subtotal DECIMAL(10,2) NOT NULL COMMENT '小计',
    INDEX idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单项表';

-- 预约表
CREATE TABLE IF NOT EXISTS appointment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '预约ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    dress_id BIGINT NOT NULL COMMENT '礼服ID',
    appointment_time DATETIME NOT NULL COMMENT '预约时间',
    contact_name VARCHAR(50) NOT NULL COMMENT '联系人姓名',
    contact_phone VARCHAR(20) NOT NULL COMMENT '联系电话',
    remark VARCHAR(500) COMMENT '备注',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待确认，1-已确认，2-已完成，3-已取消',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    INDEX idx_user_id (user_id),
    INDEX idx_dress_id (dress_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

-- 支付表
CREATE TABLE IF NOT EXISTS payment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '支付ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL COMMENT '订单编号',
    payment_no VARCHAR(50) NOT NULL UNIQUE COMMENT '支付流水号',
    amount DECIMAL(10,2) NOT NULL COMMENT '支付金额',
    payment_method TINYINT COMMENT '支付方式：1-微信，2-支付宝，3-余额',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待支付，1-成功，2-失败，3-已退款',
    payment_time DATETIME COMMENT '支付时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_order_id (order_id),
    INDEX idx_payment_no (payment_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付表';

-- 评价表
CREATE TABLE IF NOT EXISTS review (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '评价ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    dress_id BIGINT NOT NULL COMMENT '礼服ID',
    order_id BIGINT COMMENT '订单ID',
    rating TINYINT NOT NULL COMMENT '评分：1-5',
    content TEXT COMMENT '评价内容',
    images VARCHAR(1000) COMMENT '图片，多个用逗号分隔',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待审核，1-已通过，2-已拒绝',
    admin_reply TEXT COMMENT '管理员回复',
    reply_time DATETIME COMMENT '回复时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    INDEX idx_user_id (user_id),
    INDEX idx_dress_id (dress_id),
    INDEX idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价表';

-- 收藏表
CREATE TABLE IF NOT EXISTS favorite (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '收藏ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    dress_id BIGINT NOT NULL COMMENT '礼服ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_dress (user_id, dress_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

-- 购物车表
CREATE TABLE IF NOT EXISTS cart (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '购物车ID',
    user_id BIGINT NOT NULL UNIQUE COMMENT '用户ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- 购物车项表
CREATE TABLE IF NOT EXISTS cart_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    cart_id BIGINT NOT NULL COMMENT '购物车ID',
    dress_id BIGINT NOT NULL COMMENT '礼服ID',
    size VARCHAR(20) COMMENT '尺码',
    quantity INT NOT NULL DEFAULT 1 COMMENT '数量',
    type TINYINT NOT NULL DEFAULT 1 COMMENT '类型：1-购买，2-租赁',
    rental_days INT DEFAULT 0 COMMENT '租赁天数（租赁时有效）',
    selected TINYINT DEFAULT 1 COMMENT '是否选中：0-否，1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_cart_id (cart_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车项表';

-- 操作日志表
CREATE TABLE IF NOT EXISTS operation_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '日志ID',
    user_id BIGINT COMMENT '用户ID',
    username VARCHAR(50) COMMENT '用户名',
    module VARCHAR(50) COMMENT '操作模块',
    operation VARCHAR(50) COMMENT '操作类型',
    method VARCHAR(200) COMMENT '请求方法',
    params TEXT COMMENT '请求参数',
    ip VARCHAR(50) COMMENT 'IP地址',
    status TINYINT COMMENT '执行状态：0-失败，1-成功',
    error_msg VARCHAR(500) COMMENT '错误消息',
    cost_time BIGINT COMMENT '执行时长(毫秒)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 初始化管理员账号 (密码: admin123)
-- 密码加密方式: BCrypt(SHA256(原始密码))，应用启动时 DataInitConfig 会重新初始化
INSERT INTO sys_user (username, password, nickname, role, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '超级管理员', 2, 1);

-- 初始化测试用户 (密码: admin123)
-- 密码加密方式: BCrypt(SHA256(原始密码))，应用启动时 DataInitConfig 会重新初始化
INSERT INTO sys_user (username, password, nickname, phone, role, status) VALUES
('user1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '测试用户', '13800138001', 0, 1);

-- 初始化分类数据
INSERT INTO dress_category (name, description, sort_order, status) VALUES
('婚纱', '各类婚纱礼服', 1, 1),
('晚礼服', '宴会晚礼服', 2, 1),
('旗袍', '中式旗袍', 3, 1),
('西装', '男士西装', 4, 1),
('伴娘服', '伴娘礼服', 5, 1),
('敬酒服', '敬酒礼服', 6, 1);

-- 初始化礼服示例数据
INSERT INTO dress (category_id, name, description, price, rental_price, brand, color, material, main_image, stock, sales, rating, status) VALUES
(1, '梦幻星光婚纱', '奢华手工钉珠婚纱，A字版型，拖尾设计，浪漫星光刺绣点缀整件裙身，尽显新娘优雅气质', 12999.00, 899.00, 'VERA WANG', '象牙白', '真丝欧根纱+蕾丝', 'https://images.unsplash.com/photo-1710090411838-5f846e289b2e?w=800&h=1200&fit=crop', 5, 28, 4.9, 1),
(2, '高定丝绒晚礼服', '经典鱼尾版型，进口丝绒面料，深V领口设计，后背镂空蕾丝拼接，适合高端晚宴与颁奖典礼', 8599.00, 599.00, 'DIOR', '酒红色', '进口丝绒', 'https://images.unsplash.com/photo-1770777352669-f8a8d26aeb6d?w=800&h=1200&fit=crop', 8, 15, 4.8, 1),
(3, '花开富贵改良旗袍', '新中式改良旗袍，手工苏绣牡丹图案，立领盘扣设计，侧开叉优雅大方，婚礼敬酒首选', 3299.00, 299.00, '盖娅传说', '红色', '真丝提花', 'https://images.unsplash.com/photo-1772535378530-3c2faaacd4b3?w=800&h=1200&fit=crop', 12, 42, 4.7, 1),
(4, '意式经典三件套西装', '进口羊毛面料，修身版型，含西装外套+马甲+西裤，精湛剪裁贴合身型，商务婚礼两相宜', 5999.00, 399.00, 'ARMANI', '藏青色', '100%羊毛', 'https://images.unsplash.com/photo-1531630142108-cb432ed39657?w=800&h=1200&fit=crop', 10, 20, 4.8, 1),
(5, '薄荷绿伴娘礼服', '清新薄荷绿色调，雪纺面料轻盈飘逸，抹胸款搭配蝴蝶结肩带，闺蜜团拍照超上镜', 1299.00, 159.00, 'ASOS', '薄荷绿', '雪纺', 'https://images.unsplash.com/photo-1729101145966-1fb10d08cb89?w=800&h=1200&fit=crop', 20, 35, 4.6, 1),
(6, '中式凤冠霞帔敬酒服', '传统凤冠霞帔改良款，金线刺绣凤凰纹样，A字裙摆行动自如，隆重喜庆不失时尚感', 4599.00, 359.00, '兰玉', '正红色', '织锦缎', 'https://images.unsplash.com/photo-1734723527184-169ad5dc97f8?w=800&h=1200&fit=crop', 6, 18, 4.9, 1);

-- 初始化礼服图片数据
INSERT INTO dress_image (dress_id, url, sort_order, is_main) VALUES
(1, 'https://images.unsplash.com/photo-1710090411838-5f846e289b2e?w=800&h=1200&fit=crop', 0, 1),
(2, 'https://images.unsplash.com/photo-1770777352669-f8a8d26aeb6d?w=800&h=1200&fit=crop', 0, 1),
(3, 'https://images.unsplash.com/photo-1772535378530-3c2faaacd4b3?w=800&h=1200&fit=crop', 0, 1),
(4, 'https://images.unsplash.com/photo-1531630142108-cb432ed39657?w=800&h=1200&fit=crop', 0, 1),
(5, 'https://images.unsplash.com/photo-1729101145966-1fb10d08cb89?w=800&h=1200&fit=crop', 0, 1),
(6, 'https://images.unsplash.com/photo-1734723527184-169ad5dc97f8?w=800&h=1200&fit=crop', 0, 1);

-- 初始化礼服尺码数据
INSERT INTO dress_size (dress_id, size, stock) VALUES
(1, 'S', 1), (1, 'M', 2), (1, 'L', 2),
(2, 'S', 2), (2, 'M', 3), (2, 'L', 2), (2, 'XL', 1),
(3, 'S', 3), (3, 'M', 4), (3, 'L', 3), (3, 'XL', 2),
(4, 'M', 3), (4, 'L', 4), (4, 'XL', 3),
(5, 'S', 5), (5, 'M', 6), (5, 'L', 5), (5, 'XL', 4),
(6, 'S', 2), (6, 'M', 2), (6, 'L', 1), (6, 'XL', 1);
