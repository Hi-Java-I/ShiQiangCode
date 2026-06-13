package com.drstrong.health.datasync.model.mall.postsale;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("mall_postsale_order")
public class PostsaleOrderDO implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.INPUT)
    private Long id;

    /**
     * ehp售后ID
     */
    private Long eSalesId;

    /**
     * 售后单编号
     */
    private String postsaleSn;

    /**
     * 虚拟订单号
     */
    private String combineOrderSn;

    /**
     * 订单Sn
     */
    private String orderSn;

    /**
     * 订单类型
     */
    private Integer orderType;

    /**
     * 父订单Sn
     */
    private String parentOrderSn;

    /**
     * 店铺ID
     */
    private Long storeId;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 订单状态
     */
    private Integer orderSubStatus;

    /**
     * 售后状态(0:待收货未退款,1:已收货待退款,2:已结束,3:已取消,4:待收货已退款)
     */
    private Integer postsaleStatus;

    /**
     * 售后类型(0、未收货，仅退款 1、已收货，仅退款 2、已收货，退 款退货 3、未收货，退款退货）
     */
    private Integer postsaleType;

    /**
     * 退款金额(分)
     */
    private Integer returnPrice;

    /**
     * 应退金额(分)
     */
    private Integer returnShould;

    /**
     * 实付邮费(分)
     */
    private Integer freightReal;

    /**
     * 退款邮费(分)
     */
    private Integer freightReturn;

    /**
     * 应退邮费(分)
     */
    private Integer freightShould;

    /**
     * 退款时间
     */
    private LocalDateTime refundAt;

    /**
     * 退货时间
     */
    private LocalDateTime returnedAt;

    /**
     * 退款方式 0：线上，1：线下
     */
    private Integer refundMethod;

    /**
     * 联系人3
     */
    private String receiver;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 操作账户名
     */
    private String handleUserName;

    private String refundTransactionId;

    /**
     * 发起售后单原因ID
     */
    private Long startReason;


    /**
     * 取消售后单原因ID
     */
    private Long cancelReason;

    /**
     * 支付流水号
     */
    private String payTransactionId;

    /**
     * 支付方式
     * 1、微信
     */
    private Integer payType;

    /**
     * 收款渠道
     * 1、微信 2、宁波
     */
    private Integer payChannel;

    /**
     * 退货数量是否存在改动 0:不存在 1:存在
     */
    private Integer returnQuantityChanged;

    private Integer zbCallbackConfirmFlag;

    private Integer version;

    private Long createdBy;

    private LocalDateTime createdAt;

    private Long changedBy;

    private LocalDateTime changedAt;

    private Integer delFlag;
}
