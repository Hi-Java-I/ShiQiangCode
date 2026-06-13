package com.drstrong.health.im.domain.entity;

import lombok.Data;

import java.util.Date;

/**
 * <p>
 * 图文咨询订单信息表
 * </p>
 *
 * @author xushaohua
 * @since 2021-10-10
 */
@Data
public class DrMessageConsultOrder {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    private Long id;

    /**
     * 订单号
     */
    private String orderSn;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 支付金额(单位为分)
     */
    private Integer price;

    /**
     * 积分数
     */
    private Integer point;

    /**
     * 支付状态:1:待支付;2支付成功;3:支付失败;4:支付中;5:关闭5;6退款
     */
    private Integer payStatus;

    /**
     * 会话id(mysql)
     */
    private Long consultSessionId;

    /**
     * 会话id(mongo)
     */
    private String sessionId;

    /**
     * 会话状态:0:咨询中;1:已结束
     */
    private Integer consultSessionStatus;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 更新时间
     */
    private Date changedAt;

    /**
     * 更新人
     */
    private String changedBy;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 问诊状态 0：待支付 1：进行中 2:已结束 3：已取消 4：已删除
     */
    private Integer status;

}
