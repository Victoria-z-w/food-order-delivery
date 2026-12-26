package com.foodorder.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 退款申请。只登记业务流程，不发生真实资金退回。
 */
@Data
@TableName("refund_requests")
public class RefundRequest {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long userId;
    private Long storeId;
    private String reasonType;
    private BigDecimal amount;
    private String description;
    /** 申请时的订单状态，驳回后恢复 */
    private String originalStatus;
    /**
     * PENDING 待商家处理 / APPROVED 已同意 / MERCHANT_REJECTED 商家拒绝
     * PLATFORM 平台介入中 / REJECTED 平台驳回
     */
    private String status;
    private String merchantOpinion;
    private String adminOpinion;
    private LocalDateTime createdAt;
    private LocalDateTime handledAt;
}
