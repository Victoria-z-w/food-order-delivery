-- 已有 food_order 库升级到课设履约流程。可重复执行。
-- mysql -u root -p food_order < sql/course-flow.sql

DROP PROCEDURE IF EXISTS course_add_column;
DELIMITER $$
CREATE PROCEDURE course_add_column(IN tbl VARCHAR(64), IN col VARCHAR(64), IN ddl TEXT)
BEGIN
  IF NOT EXISTS (
    SELECT 1 FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = tbl AND COLUMN_NAME = col
  ) THEN
    SET @ddl = ddl;
    PREPARE stmt FROM @ddl;
    EXECUTE stmt;
    DEALLOCATE PREPARE stmt;
  END IF;
END$$
DELIMITER ;

CALL course_add_column('stores', 'intro', 'ALTER TABLE stores ADD COLUMN intro VARCHAR(500) DEFAULT NULL COMMENT ''店铺简介'' AFTER phone');
CALL course_add_column('product_skus', 'price_delta', 'ALTER TABLE product_skus ADD COLUMN price_delta DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT ''相对基础价的调整金额'' AFTER price');
CALL course_add_column('product_skus', 'is_default', 'ALTER TABLE product_skus ADD COLUMN is_default TINYINT NOT NULL DEFAULT 0 COMMENT ''1-默认规格'' AFTER price_delta');
CALL course_add_column('orders', 'pay_status', 'ALTER TABLE orders ADD COLUMN pay_status VARCHAR(20) NOT NULL DEFAULT ''UNPAID'' COMMENT ''UNPAID/PAID/REFUNDED'' AFTER status');
CALL course_add_column('orders', 'contact_name', 'ALTER TABLE orders ADD COLUMN contact_name VARCHAR(50) DEFAULT NULL AFTER remark');
CALL course_add_column('orders', 'contact_phone', 'ALTER TABLE orders ADD COLUMN contact_phone VARCHAR(20) DEFAULT NULL AFTER contact_name');
CALL course_add_column('orders', 'delivery_address', 'ALTER TABLE orders ADD COLUMN delivery_address VARCHAR(255) DEFAULT NULL AFTER contact_phone');
CALL course_add_column('orders', 'reject_reason', 'ALTER TABLE orders ADD COLUMN reject_reason VARCHAR(255) DEFAULT NULL AFTER delivery_address');
CALL course_add_column('orders', 'kitchen_issue', 'ALTER TABLE orders ADD COLUMN kitchen_issue VARCHAR(255) DEFAULT NULL AFTER reject_reason');
CALL course_add_column('orders', 'rider_id', 'ALTER TABLE orders ADD COLUMN rider_id BIGINT DEFAULT NULL AFTER kitchen_issue');
CALL course_add_column('orders', 'cook_start_at', 'ALTER TABLE orders ADD COLUMN cook_start_at DATETIME DEFAULT NULL AFTER rider_id');
CALL course_add_column('orders', 'cook_finish_at', 'ALTER TABLE orders ADD COLUMN cook_finish_at DATETIME DEFAULT NULL AFTER cook_start_at');
CALL course_add_column('orders', 'assign_time', 'ALTER TABLE orders ADD COLUMN assign_time DATETIME DEFAULT NULL AFTER cook_finish_at');
CALL course_add_column('orders', 'rider_accept_time', 'ALTER TABLE orders ADD COLUMN rider_accept_time DATETIME DEFAULT NULL AFTER assign_time');
CALL course_add_column('orders', 'pickup_time', 'ALTER TABLE orders ADD COLUMN pickup_time DATETIME DEFAULT NULL AFTER rider_accept_time');
CALL course_add_column('orders', 'deliver_time', 'ALTER TABLE orders ADD COLUMN deliver_time DATETIME DEFAULT NULL AFTER pickup_time');
CALL course_add_column('orders', 'complete_time', 'ALTER TABLE orders ADD COLUMN complete_time DATETIME DEFAULT NULL AFTER deliver_time');
CALL course_add_column('admin_users', 'phone', 'ALTER TABLE admin_users ADD COLUMN phone VARCHAR(20) DEFAULT NULL AFTER store_id');
CALL course_add_column('admin_users', 'work_status', 'ALTER TABLE admin_users ADD COLUMN work_status VARCHAR(20) DEFAULT ''ONLINE'' COMMENT ''ONLINE/OFFLINE'' AFTER phone');
CALL course_add_column('users', 'status', 'ALTER TABLE users ADD COLUMN status TINYINT NOT NULL DEFAULT 1 COMMENT ''1-正常 0-禁用'' AFTER level');
CALL course_add_column('users', 'last_active_at', 'ALTER TABLE users ADD COLUMN last_active_at DATETIME DEFAULT NULL COMMENT ''最近活跃时间'' AFTER status');

DROP PROCEDURE IF EXISTS course_add_column;

CREATE TABLE IF NOT EXISTS refund_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    store_id BIGINT NOT NULL,
    reason_type VARCHAR(40) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    description VARCHAR(500),
    original_status VARCHAR(20) NOT NULL,
    status VARCHAR(30) NOT NULL,
    merchant_opinion VARCHAR(500),
    admin_opinion VARCHAR(500),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    handled_at DATETIME DEFAULT NULL,
    INDEX idx_order_id (order_id),
    INDEX idx_store_id (store_id),
    INDEX idx_status (status)
) ENGINE=InnoDB COMMENT='退款申请';

CREATE TABLE IF NOT EXISTS order_reviews (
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

INSERT INTO admin_roles (id, code, name, description) VALUES
(5, 'MERCHANT', '商家', '维护本店菜单、接单、派骑手和审核退款'),
(6, 'KITCHEN', '后厨', '处理本店出餐'),
(7, 'RIDER', '骑手', '处理分配给自己的配送任务')
ON DUPLICATE KEY UPDATE name = VALUES(name), description = VALUES(description);

INSERT INTO admin_users (username, password, nickname, role_id, store_id, phone, work_status, status)
SELECT 'merchant', '$2b$10$mq5mLfVMiALxEIR/ZOAoP.IlyVXDtGQzDNYHD.ZMZXaHyVn95dLNK', '泰华城店商家', 5, 1, '13800001001', 'ONLINE', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM admin_users WHERE username = 'merchant');
INSERT INTO admin_users (username, password, nickname, role_id, store_id, phone, work_status, status)
SELECT 'kitchen', '$2b$10$mq5mLfVMiALxEIR/ZOAoP.IlyVXDtGQzDNYHD.ZMZXaHyVn95dLNK', '泰华城店后厨', 6, 1, '13800001002', 'ONLINE', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM admin_users WHERE username = 'kitchen');
INSERT INTO admin_users (username, password, nickname, role_id, store_id, phone, work_status, status)
SELECT 'rider', '$2b$10$mq5mLfVMiALxEIR/ZOAoP.IlyVXDtGQzDNYHD.ZMZXaHyVn95dLNK', '骑手张伟', 7, NULL, '13800001003', 'ONLINE', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM admin_users WHERE username = 'rider');
INSERT INTO admin_users (username, password, nickname, role_id, store_id, phone, work_status, status)
SELECT 'rider2', '$2b$10$mq5mLfVMiALxEIR/ZOAoP.IlyVXDtGQzDNYHD.ZMZXaHyVn95dLNK', '骑手李娜', 7, NULL, '13800001004', 'ONLINE', 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM admin_users WHERE username = 'rider2');

UPDATE orders SET pay_status = 'PAID' WHERE paid_at IS NOT NULL AND status <> 'REFUNDED' AND pay_status = 'UNPAID';
UPDATE orders SET pay_status = 'REFUNDED' WHERE status = 'REFUNDED';
UPDATE orders SET status = 'DELIVERED' WHERE status = 'DELIVERING';

UPDATE product_skus ps
JOIN products p ON ps.product_id = p.id
SET ps.price_delta = ps.price - p.price
WHERE ps.price_delta = 0 AND ps.price <> p.price;

UPDATE product_skus ps
JOIN (SELECT MIN(id) AS id FROM product_skus GROUP BY product_id) t ON ps.id = t.id
SET ps.is_default = 1
WHERE NOT EXISTS (
  SELECT 1 FROM (SELECT product_id FROM product_skus WHERE is_default = 1) d WHERE d.product_id = ps.product_id
);

UPDATE coupons SET end_time = '2027-12-31 23:59:59' WHERE end_time < '2027-01-01 00:00:00';
UPDATE stores SET
  name = '泰华城店',
  address = '潍坊市奎文区胜利东街4168号泰华城1F',
  phone = '0536-88880001',
  latitude = 36.706500,
  longitude = 119.161800,
  city = '潍坊市',
  intro = '潍坊泰华城店，现做汉堡、小食和饮品，支持外卖配送。'
WHERE id = 1;
UPDATE stores SET
  name = '万达广场店',
  address = '潍坊市奎文区东风东街282号万达广场1F',
  phone = '0536-88880002',
  latitude = 36.711200,
  longitude = 119.188600,
  city = '潍坊市',
  intro = '潍坊万达广场店，营业时间内可接单。'
WHERE id = 2;
UPDATE admin_users SET nickname = '泰华城店商家' WHERE username = 'merchant';
UPDATE admin_users SET nickname = '泰华城店后厨' WHERE username = 'kitchen';
UPDATE admin_users SET phone = '0536-88880000' WHERE username = 'admin';
