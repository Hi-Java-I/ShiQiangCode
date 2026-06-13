package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <pre>
 * 退款表
 * </pre>
 *
 * @author 王泽浩
 * @date 2017年09月09日
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("service_refund_info")
public class ServiceRefundInfo implements Serializable {

    /**
     * 待退款
     */
    public static final int ORDER_STATUS_WAIT = 1;

    /**
     * 退款成功
     */
    public static final int ORDER_STATUS_SUCCEED = 2;

    /**
     * 退款失败
     */
    public static final int ORDER_STATUS_FAIL = 3;

    /**
     * 全额退款
     */
    public static final int FULL_REFUND = 0;

    /**
     * 部分退款
     */
    public static final int NOT_FULL_REFUND = 1;

    private static final long serialVersionUID = -1766662852967937609L;

    /**
     * The Id.
     */
    private Long id;

    /**
     * 订单号，不能重复，只能唯一
     */
    private String orderSn;

    /**
     * 交易流水单号
     */
    private String tradeSn;

    /**
     * 退款单号
     */
    private String refundOrderSn;

    /**
     * 退款金额
     */
    private Integer price;

    /**
     * 订单状态 1：待退款，2：已退款，3：退款失败 默认1
     */
    private Integer status;

    /**
     * 业务类型 1：个性自定义收费 2：图文咨询收费 3：打赏 4：视频
     */
    private Integer type;

    /**
     * 错误编码
     */
    private String failCode;

    /**
     * 错误描述
     */
    private String failMsg;

    /**
     * 是否全额退款，0：全额退款 1：部分退款
     */
    private Integer fullRefund;

    /**
     * 退款回调通知
     */
    private String notifyBusinessUrl;
    /**
     * 业务通知状态（0：待通知 1：通知成功 2：通知失败）
     */
    private Integer notifyBusinessStatus;

    /**
     * 虚拟父订单号
     */
    private String combineOrderSn;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 乐观锁
     */
    private Integer version;
}
