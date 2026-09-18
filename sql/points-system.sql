USE food_order;

-- 用户积分账户
CREATE TABLE IF NOT EXISTS user_points (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    current_points INT NOT NULL DEFAULT 0 COMMENT '当前可用积分',
    total_points INT NOT NULL DEFAULT 0 COMMENT '累计获得',
    used_points INT NOT NULL DEFAULT 0 COMMENT '累计使用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB COMMENT='用户积分账户';

-- 积分流水（新表，替代旧 points_records）
CREATE TABLE IF NOT EXISTS point_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    type VARCHAR(32) NOT NULL COMMENT 'EARN_ORDER/EARN_SIGN/EXCHANGE/ADMIN_ADD/ADMIN_DEDUCT',
    points INT NOT NULL COMMENT '正数增加，负数扣除',
    before_points INT NOT NULL DEFAULT 0,
    after_points INT NOT NULL DEFAULT 0,
    business_id BIGINT DEFAULT NULL COMMENT '订单ID/兑换记录ID等',
    remark VARCHAR(255) DEFAULT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_type (type),
    INDEX idx_business_id (business_id),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB COMMENT='积分流水';

-- 积分规则
CREATE TABLE IF NOT EXISTS point_rules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    rule_type VARCHAR(32) NOT NULL UNIQUE COMMENT 'ORDER_CONSUME等',
    rule_name VARCHAR(64) NOT NULL,
    rule_value DECIMAL(10,2) NOT NULL DEFAULT 1 COMMENT '如每元获得积分数',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='积分规则';

-- 积分兑换商品
CREATE TABLE IF NOT EXISTS point_products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(128) NOT NULL,
    image VARCHAR(512) DEFAULT NULL,
    type VARCHAR(32) NOT NULL DEFAULT 'COUPON' COMMENT 'COUPON等',
    need_points INT NOT NULL,
    coupon_id BIGINT DEFAULT NULL,
    stock INT NOT NULL DEFAULT 0,
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1上架 0下架',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_status (status)
) ENGINE=InnoDB COMMENT='积分兑换商品';

-- 积分兑换记录
CREATE TABLE IF NOT EXISTS point_exchange_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    point_product_id BIGINT NOT NULL,
    consume_points INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'SUCCESS',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB COMMENT='积分兑换记录';

INSERT INTO point_rules (rule_type, rule_name, rule_value, status)
SELECT 'ORDER_CONSUME', '消费积分', 1.00, 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM point_rules WHERE rule_type = 'ORDER_CONSUME');

-- 从 users 表初始化积分账户
INSERT INTO user_points (user_id, current_points, total_points, used_points)
SELECT u.id, IFNULL(u.points, 0), IFNULL(u.points, 0), 0 FROM users u
WHERE NOT EXISTS (SELECT 1 FROM user_points up WHERE up.user_id = u.id);

-- 示例积分商品（关联第一张优惠券，可按需修改）
INSERT INTO point_products (name, image, type, need_points, coupon_id, stock, status)
SELECT '积分兑换优惠券', '/static/products/cola.jpg', 'COUPON', 500, (SELECT MIN(id) FROM coupons), 999, 1
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM point_products)
  AND EXISTS (SELECT 1 FROM coupons);
