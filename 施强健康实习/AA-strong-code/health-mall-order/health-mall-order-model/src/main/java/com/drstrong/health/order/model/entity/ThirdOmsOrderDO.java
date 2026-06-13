package com.drstrong.health.order.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author huangpeng
 * @description ThirdPostSaleOrderDO
 * @since 2025/7/8
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@TableName("third_oms_order")
public class ThirdOmsOrderDO implements Serializable {

    private static final long serialVersionUID = 1L;
    public static final Integer SOURCETYPE_WANLINIU = 1;
    public static final Integer ALREADY_PUSH = 1;
    public static final Integer NOT_PUSH = 0;

    /**
     * 自增主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 订单ID
     */
    private String orderId;

    /**
     * 订单编号
     */
    private String orderSn;

    /**
     * 用户唯一标识
     */
    private String userId;

    /**
     * 订单来源：1-万里牛erp
     */
    private Integer sourceType;

    /**
     * 订单状态
     */
    private Integer orderStatus;

    /**
     * 店铺名称
     */
    private String shopName;

    /**
     * 支付方式
     */
    private String payType;

    /**
     * 支付流水号
     */
    private String payTransactionId;

    /***
     * 实际支付金额(分)
     */
    private Long payTotalAmount;

    /**
     * 运费金额(分)
     */
    private Long deliveryAmount;

    /**
     * 订单总金额(分)
     */
    private Long productTotalAmount;

    /**
     * 下单时间
     */
    private LocalDateTime orderTime;

    /**
     * 支付时间
     */
    private LocalDateTime paymentTime;

    /**
     * 发货时间
     */
    private LocalDateTime deliveryTime;

    /**
     * 订单完成时间
     */
    private LocalDateTime completedTime;

    /**
     * 订单推送中宝状态,0-未推送,1-已推送
     */
    private Integer zbPushStatus;

    /**
     * 订单推送中宝时间
     */
    private LocalDateTime zbPushTime;

    /**
     * 最后一次同步时间
     */
    private LocalDateTime lastSyncTime;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @TableField(value = "created_by", fill = FieldFill.INSERT)
    private Long createdBy;

    @TableField(value = "changed_at", fill = FieldFill.INSERT_UPDATE)
    @Builder.Default
    private LocalDateTime changedAt = LocalDateTime.now();

    @TableField(value = "changed_by", fill = FieldFill.INSERT_UPDATE)
    private Long changedBy;

    @Builder.Default
    private Boolean delFlag = Boolean.FALSE;
}
