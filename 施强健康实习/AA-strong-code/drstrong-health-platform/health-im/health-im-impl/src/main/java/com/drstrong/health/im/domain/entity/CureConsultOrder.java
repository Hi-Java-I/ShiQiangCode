package com.drstrong.health.im.domain.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * <p>
 * 问诊订单
 * </p>
 *
 * @author xushaohua
 * @since 2021-10-10
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CureConsultOrder extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 问诊id
     */
    private Long consultId;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 应付金额，以分为单位
     */
    private Integer shouldPayAmount;

    /**
     * 优惠金额，以分为单位
     */
    private Integer discountAmount;

    /**
     * 支付状态：0待支付、1支付失败、2支付成功、3取消支付
     */
    private Integer payStatus;

    /**
     * 支付方式：0微信、1支付宝
     */
    private Integer payWay;

    /**
     * 支付时间
     */
    private Date payTime;

    /**
     * 取消时间
     */
    private Date cancelTime;

}
