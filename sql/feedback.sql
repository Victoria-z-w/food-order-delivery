USE food_order;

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
