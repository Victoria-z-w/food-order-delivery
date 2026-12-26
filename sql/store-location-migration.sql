-- 已有 food_order 库执行：为 stores 表补充省/区与坐标精度
ALTER TABLE stores ADD COLUMN province VARCHAR(50) DEFAULT NULL COMMENT '省' AFTER address;
ALTER TABLE stores ADD COLUMN district VARCHAR(50) DEFAULT NULL COMMENT '区/县' AFTER city;
ALTER TABLE stores MODIFY COLUMN latitude DECIMAL(10, 7) DEFAULT NULL;
ALTER TABLE stores MODIFY COLUMN longitude DECIMAL(10, 7) DEFAULT NULL;

-- 若 province / district 已存在，请跳过对应 ALTER 语句
