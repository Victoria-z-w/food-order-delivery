-- ============================================================
-- 餐饮点餐系统数据库初始化脚本
-- MySQL 8.0+
-- ============================================================

CREATE DATABASE IF NOT EXISTS food_order DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE food_order;

-- ----------------------------
-- 用户表
-- ----------------------------
DROP TABLE IF EXISTS users;
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    openid VARCHAR(64) NOT NULL UNIQUE COMMENT '微信openid',
    nickname VARCHAR(64) DEFAULT '微信用户',
    avatar VARCHAR(512) DEFAULT NULL,
    phone VARCHAR(20) DEFAULT NULL,
    points INT DEFAULT 0 COMMENT '积分',
    level INT DEFAULT 1 COMMENT '会员等级',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1-正常 0-禁用',
    last_active_at DATETIME DEFAULT NULL COMMENT '最近活跃时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_openid (openid)
) ENGINE=InnoDB COMMENT='小程序用户';

-- ----------------------------
-- 门店表
-- ----------------------------
DROP TABLE IF EXISTS stores;
CREATE TABLE stores (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    address VARCHAR(255) NOT NULL,
    province VARCHAR(50) DEFAULT NULL,
    phone VARCHAR(20),
    intro VARCHAR(500) DEFAULT NULL COMMENT '店铺简介',
    latitude DECIMAL(10,7) DEFAULT NULL,
    longitude DECIMAL(10,7) DEFAULT NULL,
    business_hours VARCHAR(50) DEFAULT '09:00-22:00',
    status TINYINT DEFAULT 1 COMMENT '1-营业中 0-休息中',
    city VARCHAR(50),
    district VARCHAR(50) DEFAULT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='门店';

-- ----------------------------
-- 商品分类表
-- ----------------------------
DROP TABLE IF EXISTS categories;
CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    store_id BIGINT NOT NULL,
    name VARCHAR(50) NOT NULL,
    icon VARCHAR(512) DEFAULT NULL,
    sort INT DEFAULT 0,
    status TINYINT DEFAULT 1 COMMENT '1-启用 0-禁用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_store_id (store_id)
) ENGINE=InnoDB COMMENT='商品分类';

-- ----------------------------
-- 商品表
-- ----------------------------
DROP TABLE IF EXISTS products;
CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_id BIGINT NOT NULL,
    store_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    image VARCHAR(512),
    price DECIMAL(10,2) NOT NULL,
    original_price DECIMAL(10,2),
    monthly_sales INT DEFAULT 0,
    stock INT DEFAULT 999,
    status TINYINT DEFAULT 1 COMMENT '1-上架 0-下架',
    tags VARCHAR(100) COMMENT 'hot,new,recommend',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category_id (category_id),
    INDEX idx_store_id (store_id)
) ENGINE=InnoDB COMMENT='商品';

-- ----------------------------
-- 商品SKU表
-- ----------------------------
DROP TABLE IF EXISTS product_skus;
CREATE TABLE product_skus (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    sku_name VARCHAR(50) NOT NULL COMMENT '规格名',
    sku_values VARCHAR(100) NOT NULL COMMENT '规格值',
    price DECIMAL(10,2) NOT NULL COMMENT '实际单价',
    price_delta DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '相对基础价的调整金额',
    is_default TINYINT NOT NULL DEFAULT 0 COMMENT '1-默认规格',
    stock INT DEFAULT 999,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB COMMENT='商品SKU';

-- ----------------------------
-- 购物车表
-- ----------------------------
DROP TABLE IF EXISTS cart;
CREATE TABLE cart (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    sku_id BIGINT DEFAULT NULL,
    quantity INT NOT NULL DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB COMMENT='购物车';

-- ----------------------------
-- 订单表
-- ----------------------------
DROP TABLE IF EXISTS orders;
CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(32) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    store_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING_PAYMENT',
    pay_status VARCHAR(20) NOT NULL DEFAULT 'UNPAID' COMMENT 'UNPAID/PAID/REFUNDED',
    delivery_type VARCHAR(20) NOT NULL COMMENT 'DELIVERY/PICKUP',
    total_amount DECIMAL(10,2) NOT NULL,
    discount_amount DECIMAL(10,2) DEFAULT 0,
    delivery_fee DECIMAL(10,2) DEFAULT 0,
    packing_fee DECIMAL(10,2) DEFAULT 0,
    pay_amount DECIMAL(10,2) NOT NULL,
    address_id BIGINT DEFAULT NULL,
    user_coupon_id BIGINT DEFAULT NULL,
    remark VARCHAR(255),
    contact_name VARCHAR(50) DEFAULT NULL,
    contact_phone VARCHAR(20) DEFAULT NULL,
    delivery_address VARCHAR(255) DEFAULT NULL,
    reject_reason VARCHAR(255) DEFAULT NULL,
    kitchen_issue VARCHAR(255) DEFAULT NULL,
    rider_id BIGINT DEFAULT NULL,
    cook_start_at DATETIME DEFAULT NULL,
    cook_finish_at DATETIME DEFAULT NULL,
    assign_time DATETIME DEFAULT NULL,
    rider_accept_time DATETIME DEFAULT NULL,
    pickup_time DATETIME DEFAULT NULL,
    deliver_time DATETIME DEFAULT NULL,
    complete_time DATETIME DEFAULT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    paid_at DATETIME DEFAULT NULL,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_order_no (order_no),
    INDEX idx_status (status),
    INDEX idx_rider_id (rider_id)
) ENGINE=InnoDB COMMENT='订单';

-- ----------------------------
-- 订单明细表
-- ----------------------------
DROP TABLE IF EXISTS order_items;
CREATE TABLE order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    product_name VARCHAR(100) NOT NULL,
    product_image VARCHAR(512),
    sku_name VARCHAR(100),
    price DECIMAL(10,2) NOT NULL,
    quantity INT NOT NULL,
    INDEX idx_order_id (order_id)
) ENGINE=InnoDB COMMENT='订单明细';

-- ----------------------------
-- 收货地址表
-- ----------------------------
DROP TABLE IF EXISTS addresses;
CREATE TABLE addresses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    name VARCHAR(50) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    province VARCHAR(50),
    city VARCHAR(50),
    district VARCHAR(50),
    address VARCHAR(255) NOT NULL,
    longitude DECIMAL(10,6),
    latitude DECIMAL(10,6),
    is_default TINYINT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB COMMENT='收货地址';

-- ----------------------------
-- 优惠券表
-- ----------------------------
DROP TABLE IF EXISTS coupons;
CREATE TABLE coupons (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    discount_amount DECIMAL(10,2) NOT NULL,
    minimum_amount DECIMAL(10,2) DEFAULT 0,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    status TINYINT DEFAULT 1,
    total_count INT DEFAULT 1000,
    received_count INT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='优惠券';

-- ----------------------------
-- 用户优惠券表
-- ----------------------------
DROP TABLE IF EXISTS user_coupons;
CREATE TABLE user_coupons (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    coupon_id BIGINT NOT NULL,
    status VARCHAR(20) DEFAULT 'UNUSED' COMMENT 'UNUSED/USED/EXPIRED',
    used_at DATETIME DEFAULT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB COMMENT='用户优惠券';

-- ----------------------------
-- 收藏表
-- ----------------------------
DROP TABLE IF EXISTS favorites;
CREATE TABLE favorites (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_product (user_id, product_id)
) ENGINE=InnoDB COMMENT='商品收藏';

-- ----------------------------
-- Banner表
-- ----------------------------
DROP TABLE IF EXISTS banners;
CREATE TABLE banners (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    image VARCHAR(512) NOT NULL,
    title VARCHAR(100),
    link_type VARCHAR(20) COMMENT 'product/activity/menu',
    link_id BIGINT DEFAULT NULL,
    sort INT DEFAULT 0,
    status TINYINT DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='首页Banner';

-- ----------------------------
-- 积分会员体系
-- ----------------------------
DROP TABLE IF EXISTS point_exchange_records;
DROP TABLE IF EXISTS point_products;
DROP TABLE IF EXISTS point_records;
DROP TABLE IF EXISTS point_rules;
DROP TABLE IF EXISTS user_points;
DROP TABLE IF EXISTS points_records;

CREATE TABLE user_points (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    current_points INT NOT NULL DEFAULT 0,
    total_points INT NOT NULL DEFAULT 0,
    used_points INT NOT NULL DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB COMMENT='用户积分账户';

CREATE TABLE point_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    type VARCHAR(32) NOT NULL,
    points INT NOT NULL,
    before_points INT NOT NULL DEFAULT 0,
    after_points INT NOT NULL DEFAULT 0,
    business_id BIGINT DEFAULT NULL,
    remark VARCHAR(255) DEFAULT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_type (type),
    INDEX idx_business_id (business_id)
) ENGINE=InnoDB COMMENT='积分流水';

CREATE TABLE point_rules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    rule_type VARCHAR(32) NOT NULL UNIQUE,
    rule_name VARCHAR(64) NOT NULL,
    rule_value DECIMAL(10,2) NOT NULL DEFAULT 1,
    status TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='积分规则';

CREATE TABLE point_products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(128) NOT NULL,
    image VARCHAR(512) DEFAULT NULL,
    type VARCHAR(32) NOT NULL DEFAULT 'COUPON',
    need_points INT NOT NULL,
    coupon_id BIGINT DEFAULT NULL,
    stock INT NOT NULL DEFAULT 0,
    status TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='积分兑换商品';

CREATE TABLE point_exchange_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    point_product_id BIGINT NOT NULL,
    consume_points INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'SUCCESS',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB COMMENT='积分兑换记录';

-- ----------------------------
-- 意见反馈表
-- ----------------------------
DROP TABLE IF EXISTS feedbacks;
CREATE TABLE feedbacks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    product_id BIGINT DEFAULT NULL COMMENT '来源商品，从商品页反馈时记录',
    product_name VARCHAR(100) DEFAULT NULL COMMENT '提交时的商品名称',
    content TEXT NOT NULL,
    contact VARCHAR(100) DEFAULT NULL COMMENT '用户留下的联系方式',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/PROCESSED',
    admin_reply VARCHAR(500) DEFAULT NULL COMMENT '管理员备注或回复',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB COMMENT='用户意见反馈';

-- ----------------------------
-- 管理员表
-- ----------------------------
DROP TABLE IF EXISTS admin_users;
CREATE TABLE admin_users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    nickname VARCHAR(50),
    avatar VARCHAR(512),
    role_id BIGINT NOT NULL,
    store_id BIGINT DEFAULT NULL,
    phone VARCHAR(20) DEFAULT NULL,
    work_status VARCHAR(20) DEFAULT 'ONLINE' COMMENT 'ONLINE/OFFLINE',
    status TINYINT DEFAULT 1,
    last_login_at DATETIME DEFAULT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='管理员';

-- ----------------------------
-- 管理员角色表
-- ----------------------------
DROP TABLE IF EXISTS admin_roles;
CREATE TABLE admin_roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(50) NOT NULL,
    description VARCHAR(255),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='管理员角色';

-- ----------------------------
-- 管理员权限表
-- ----------------------------
DROP TABLE IF EXISTS admin_permissions;
CREATE TABLE admin_permissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    module VARCHAR(50),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='管理员权限';

-- ----------------------------
-- 角色权限关联表
-- ----------------------------
DROP TABLE IF EXISTS admin_role_permissions;
CREATE TABLE admin_role_permissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    UNIQUE KEY uk_role_permission (role_id, permission_id)
) ENGINE=InnoDB COMMENT='角色权限关联';

-- ----------------------------
-- 操作日志表
-- ----------------------------
DROP TABLE IF EXISTS operation_logs;
CREATE TABLE operation_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    admin_id BIGINT,
    admin_name VARCHAR(50),
    module VARCHAR(50),
    action VARCHAR(50),
    content TEXT,
    ip VARCHAR(50),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_admin_id (admin_id)
) ENGINE=InnoDB COMMENT='操作日志';

DROP TABLE IF EXISTS refund_requests;
CREATE TABLE refund_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    store_id BIGINT NOT NULL,
    reason_type VARCHAR(40) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    description VARCHAR(500),
    original_status VARCHAR(20) NOT NULL,
    status VARCHAR(30) NOT NULL COMMENT 'PENDING/APPROVED/MERCHANT_REJECTED/PLATFORM/REJECTED',
    merchant_opinion VARCHAR(500),
    admin_opinion VARCHAR(500),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    handled_at DATETIME DEFAULT NULL,
    INDEX idx_order_id (order_id),
    INDEX idx_store_id (store_id),
    INDEX idx_status (status)
) ENGINE=InnoDB COMMENT='退款申请';

DROP TABLE IF EXISTS order_reviews;
CREATE TABLE order_reviews (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    store_id BIGINT NOT NULL,
    product_score TINYINT NOT NULL,
    store_score TINYINT NOT NULL,
    content VARCHAR(500),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_store_id (store_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB COMMENT='订单评价';

-- ============================================================
-- 初始化数据
-- ============================================================

-- 角色
INSERT INTO admin_roles (id, code, name, description) VALUES
(1, 'SUPER_ADMIN', '超级管理员', '拥有全部权限'),
(2, 'ADMIN', '管理员', '系统管理权限'),
(3, 'STORE_MANAGER', '门店经理', '门店及订单管理'),
(4, 'STAFF', '店员', '基础订单处理'),
(5, 'MERCHANT', '商家', '维护本店菜单、接单、派骑手和审核退款'),
(6, 'KITCHEN', '后厨', '处理本店出餐'),
(7, 'RIDER', '骑手', '处理分配给自己的配送任务');

-- 权限
INSERT INTO admin_permissions (id, code, name, module) VALUES
(1, 'dashboard:view', '查看仪表盘', 'dashboard'),
(2, 'product:manage', '商品管理', 'product'),
(3, 'category:manage', '分类管理', 'category'),
(4, 'order:manage', '订单管理', 'order'),
(5, 'user:view', '用户查看', 'user'),
(6, 'coupon:manage', '优惠券管理', 'coupon'),
(7, 'banner:manage', 'Banner管理', 'banner'),
(8, 'store:manage', '门店管理', 'store'),
(9, 'admin:manage', '管理员管理', 'admin');

-- 角色权限（SUPER_ADMIN 全部权限）
INSERT INTO admin_role_permissions (role_id, permission_id)
SELECT 1, id FROM admin_permissions;

INSERT INTO admin_role_permissions (role_id, permission_id) VALUES
(2, 1), (2, 2), (2, 3), (2, 4), (2, 5), (2, 6), (2, 7), (2, 8),
(3, 1), (3, 2), (3, 3), (3, 4), (3, 8),
(4, 1), (4, 4);

-- 默认账号密码均为 admin123
INSERT INTO admin_users (username, password, nickname, role_id, store_id, phone, work_status, status) VALUES
('admin', '$2b$10$mq5mLfVMiALxEIR/ZOAoP.IlyVXDtGQzDNYHD.ZMZXaHyVn95dLNK', '平台管理员', 1, NULL, '0536-88880000', 'ONLINE', 1),
('merchant', '$2b$10$mq5mLfVMiALxEIR/ZOAoP.IlyVXDtGQzDNYHD.ZMZXaHyVn95dLNK', '泰华城店商家', 5, 1, '13800001001', 'ONLINE', 1),
('kitchen', '$2b$10$mq5mLfVMiALxEIR/ZOAoP.IlyVXDtGQzDNYHD.ZMZXaHyVn95dLNK', '泰华城店后厨', 6, 1, '13800001002', 'ONLINE', 1),
('rider', '$2b$10$mq5mLfVMiALxEIR/ZOAoP.IlyVXDtGQzDNYHD.ZMZXaHyVn95dLNK', '骑手张伟', 7, NULL, '13800001003', 'ONLINE', 1),
('rider2', '$2b$10$mq5mLfVMiALxEIR/ZOAoP.IlyVXDtGQzDNYHD.ZMZXaHyVn95dLNK', '骑手李娜', 7, NULL, '13800001004', 'ONLINE', 1);

-- 门店
INSERT INTO stores (id, name, address, phone, latitude, longitude, business_hours, status, city) VALUES
(1, '泰华城店', '潍坊市奎文区胜利东街4168号泰华城1F', '0536-88880001', 36.706500, 119.161800, '09:00-22:00', 1, '潍坊市'),
(2, '万达广场店', '潍坊市奎文区东风东街282号万达广场1F', '0536-88880002', 36.711200, 119.188600, '10:00-22:30', 1, '潍坊市');

-- 分类（8个）
INSERT INTO categories (id, store_id, name, icon, sort, status) VALUES
(1, 1, '推荐', '/static/icons/recommend.png', 1, 1),
(2, 1, '套餐', '/static/icons/combo.png', 2, 1),
(3, 1, '汉堡', '/static/icons/burger.png', 3, 1),
(4, 1, '小吃', '/static/icons/snack.png', 4, 1),
(5, 1, '饮品', '/static/icons/drink.png', 5, 1),
(6, 1, '沙拉', '/static/icons/salad.png', 6, 1),
(7, 1, '甜品', '/static/icons/dessert.png', 7, 1),
(8, 1, '其他', '/static/icons/other.png', 8, 1);

-- 商品（30个）
INSERT INTO products (id, category_id, store_id, name, description, image, price, original_price, monthly_sales, stock, status, tags) VALUES
(1, 2, 1, '经典牛肉堡套餐', '精选澳洲牛肉，搭配新鲜蔬菜和薯条可乐', '/static/products/combo1.jpg', 28.90, 35.00, 326, 100, 1, 'hot,recommend'),
(2, 2, 1, '双层芝士堡套餐', '双层牛肉饼加芝士，满足你的胃', '/static/products/combo2.jpg', 32.90, 38.00, 218, 100, 1, 'hot'),
(3, 2, 1, '鸡腿堡套餐', '酥脆鸡腿堡配薯条和饮料', '/static/products/combo3.jpg', 26.90, 32.00, 189, 100, 1, 'recommend'),
(4, 2, 1, '儿童欢乐套餐', '小份汉堡+小薯+果汁，适合儿童', '/static/products/combo4.jpg', 22.90, 28.00, 156, 100, 1, NULL),
(5, 3, 1, '经典牛肉堡', '100%纯牛肉饼，经典美味', '/static/products/burger1.jpg', 18.90, 22.00, 412, 100, 1, 'hot'),
(6, 3, 1, '双层芝士堡', '双层牛肉双层芝士', '/static/products/burger2.jpg', 22.90, 26.00, 298, 100, 1, 'hot'),
(7, 3, 1, '培根牛肉堡', '牛肉饼加培根片', '/static/products/burger3.jpg', 21.90, 25.00, 176, 100, 1, NULL),
(8, 3, 1, '麦辣鸡腿堡', '香辣酥脆鸡腿', '/static/products/burger4.jpg', 17.90, 20.00, 345, 100, 1, 'hot'),
(9, 3, 1, '板烧鸡腿堡', '板烧工艺，鲜嫩多汁', '/static/products/burger5.jpg', 19.90, 23.00, 267, 100, 1, NULL),
(10, 3, 1, '鱼排堡', '深海鳕鱼排', '/static/products/burger6.jpg', 16.90, 19.00, 98, 100, 1, NULL),
(11, 4, 1, '黄金薯条', '外酥里嫩经典薯条', '/static/products/fries.jpg', 9.90, 12.00, 523, 100, 1, 'hot'),
(12, 4, 1, '鸡米花', '香酥鸡米花', '/static/products/popcorn.jpg', 12.90, 15.00, 387, 100, 1, NULL),
(13, 4, 1, '洋葱圈', '酥脆洋葱圈', '/static/products/onion.jpg', 11.90, 14.00, 145, 100, 1, NULL),
(14, 4, 1, '鸡翅（6个）', '奥尔良烤翅', '/static/products/wings.jpg', 18.90, 22.00, 234, 100, 1, 'hot'),
(15, 4, 1, '鸡块（5个）', '上校鸡块', '/static/products/nuggets.jpg', 10.90, 13.00, 312, 100, 1, NULL),
(16, 5, 1, '可乐', '经典可口可乐', '/static/products/cola.jpg', 6.90, 8.00, 678, 100, 1, NULL),
(17, 5, 1, '雪碧', '清爽柠檬味', '/static/products/sprite.jpg', 6.90, 8.00, 456, 100, 1, NULL),
(18, 5, 1, '橙汁', '鲜榨橙汁', '/static/products/orange.jpg', 8.90, 10.00, 234, 100, 1, NULL),
(19, 5, 1, '奶茶', '经典港式奶茶', '/static/products/milktea.jpg', 12.90, 15.00, 389, 100, 1, 'hot'),
(20, 5, 1, '柠檬茶', '手打柠檬茶', '/static/products/lemontea.jpg', 10.90, 13.00, 267, 100, 1, 'new'),
(21, 6, 1, '凯撒沙拉', '罗马生菜配凯撒酱', '/static/products/caesar.jpg', 22.90, 26.00, 89, 100, 1, NULL),
(22, 6, 1, '水果沙拉', '时令新鲜水果', '/static/products/fruit.jpg', 18.90, 22.00, 67, 100, 1, 'new'),
(23, 6, 1, '鸡肉沙拉', '低脂鸡胸肉沙拉', '/static/products/chicken_salad.jpg', 24.90, 28.00, 78, 100, 1, NULL),
(24, 7, 1, '蛋挞（2个）', '葡式蛋挞', '/static/products/egg_tart.jpg', 8.90, 10.00, 234, 100, 1, NULL),
(25, 7, 1, '圣代', '巧克力/草莓圣代', '/static/products/sundae.jpg', 9.90, 12.00, 189, 100, 1, 'hot'),
(26, 7, 1, '苹果派', '热腾腾苹果派', '/static/products/apple_pie.jpg', 7.90, 9.00, 156, 100, 1, NULL),
(27, 1, 1, '新品照烧鸡腿堡', '日式照烧风味', '/static/products/teriyaki.jpg', 20.90, 24.00, 45, 100, 1, 'new,recommend'),
(28, 1, 1, '黑松露牛肉堡', '黑松露酱配和牛', '/static/products/truffle.jpg', 35.90, 42.00, 23, 100, 1, 'new'),
(29, 8, 1, '纸巾', '餐巾纸', '/static/products/tissue.jpg', 0.50, 1.00, 50, 999, 1, NULL),
(30, 8, 1, '番茄酱', '额外番茄酱', '/static/products/ketchup.jpg', 1.00, 1.50, 30, 999, 1, NULL);

-- SKU（部分商品有规格）
INSERT INTO product_skus (product_id, sku_name, sku_values, price, stock) VALUES
(1, '薯条', '标准份', 28.90, 100),
(1, '薯条', '大份', 31.90, 100),
(1, '饮料', '可乐', 28.90, 100),
(1, '饮料', '雪碧', 28.90, 100),
(1, '饮料', '橙汁', 29.90, 100),
(2, '薯条', '标准份', 32.90, 100),
(2, '薯条', '大份', 35.90, 100),
(16, '规格', '中杯', 6.90, 100),
(16, '规格', '大杯', 8.90, 100),
(19, '甜度', '正常糖', 12.90, 100),
(19, '甜度', '少糖', 12.90, 100),
(19, '甜度', '无糖', 12.90, 100),
(25, '口味', '巧克力', 9.90, 100),
(25, '口味', '草莓', 9.90, 100);

-- 万达广场店：复制分类与商品（与泰华城店同款菜单）
INSERT INTO categories (store_id, name, icon, sort, status)
SELECT 2, name, icon, sort, status FROM categories WHERE store_id = 1;

INSERT INTO products (category_id, store_id, name, description, image, price, original_price, monthly_sales, stock, status, tags)
SELECT c2.id, 2, p.name, p.description, p.image, p.price, p.original_price, p.monthly_sales, p.stock, p.status, p.tags
FROM products p
JOIN categories c1 ON p.category_id = c1.id AND c1.store_id = 1
JOIN categories c2 ON c2.store_id = 2 AND c2.name = c1.name;

INSERT INTO product_skus (product_id, sku_name, sku_values, price, stock)
SELECT p2.id, ps.sku_name, ps.sku_values, ps.price, ps.stock
FROM product_skus ps
JOIN products p1 ON ps.product_id = p1.id AND p1.store_id = 1
JOIN products p2 ON p2.store_id = 2 AND p2.name = p1.name;

-- Banner（3个）
INSERT INTO banners (image, title, link_type, link_id, sort, status) VALUES
('/static/banners/banner1.jpg', '美味汉堡 元气一整天', 'menu', NULL, 1, 1),
('/static/banners/banner2.jpg', '精选食材 · 新鲜现做', 'product', 1, 2, 1),
('/static/banners/banner3.jpg', '新品上市 限时优惠', 'activity', NULL, 3, 1);

-- 优惠券（5张）
INSERT INTO coupons (name, discount_amount, minimum_amount, start_time, end_time, status, total_count) VALUES
('新人专享5元券', 5.00, 20.00, '2024-01-01 00:00:00', '2026-12-31 23:59:59', 1, 10000),
('满30减8', 8.00, 30.00, '2024-01-01 00:00:00', '2026-12-31 23:59:59', 1, 5000),
('满50减15', 15.00, 50.00, '2024-01-01 00:00:00', '2026-12-31 23:59:59', 1, 3000),
('周末特惠10元', 10.00, 40.00, '2024-01-01 00:00:00', '2026-12-31 23:59:59', 1, 2000),
('生日专属20元', 20.00, 60.00, '2024-01-01 00:00:00', '2027-12-31 23:59:59', 1, 1000);

UPDATE product_skus ps
JOIN products p ON ps.product_id = p.id
SET ps.price_delta = ps.price - p.price;

UPDATE product_skus ps
JOIN (SELECT MIN(id) AS id FROM product_skus GROUP BY product_id) t ON ps.id = t.id
SET ps.is_default = 1;

UPDATE stores SET intro = '潍坊泰华城店，现做汉堡、小食和饮品，支持外卖配送。' WHERE id = 1;
UPDATE stores SET intro = '潍坊万达广场店，营业时间内可接单。' WHERE id = 2;

INSERT INTO point_rules (rule_type, rule_name, rule_value, status) VALUES
('ORDER_CONSUME', '消费积分', 1.00, 1);

INSERT INTO point_products (name, image, type, need_points, coupon_id, stock, status) VALUES
('新人5元券兑换', '/static/products/cola.jpg', 'COUPON', 500, 1, 999, 1),
('满30减8券兑换', '/static/products/cola.jpg', 'COUPON', 800, 2, 999, 1);
