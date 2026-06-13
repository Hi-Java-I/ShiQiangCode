package com.drstrong.health.datasync.model.mall.payment;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author huangpeng
 * @description PaymentRefundInfoDO
 * @since 2024/1/18
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("payment_refund_info")
public class PaymentRefundInfoDO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 订单编号
     */
    private String orderSn;

    /**
     * 订单编号
     */
    private String combineOrderSn;
    /**
     * 支付单号
     */
    private String tradeSn;
    /**
     * 售后单号 对应退款单号
     */
    private Long postSaleOrderId;
    /**
     * 售后单号 对应退款单号
     */
    private String postSaleOrderSn;

    /**
     * 上游系统交易单号
     */
    private String transactionId;

    /**
     * 支付状态：1已申请退款 2已退款
     */
    private Integer refundStatus;
    /**
     * 支付账户sn 与配置文件中的channel-sn对应
     * 连表查
     */
    private String channelSn;
    /**
     * 退款金额(单位为分)
     */
    private Integer refundFee;

    /**
     * 业务回调地址/业务回调topic/业务回调服务名称
     */
    private String notifyBusinessWay;

    /**
     * 回调类型 1 mq 2 http 3服务间feign调用
     */
    private Integer notifyType;

    /**
     * 创建时间  退款申请时间
     */
    private LocalDateTime createdAt;

    /**
     * 修改时间 一般为退款回调时间
     */
    private LocalDateTime changedAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 乐观锁
     */
    private Integer version;

    /**
     * 是否已删除
     */
    private Integer delFlag;
}
