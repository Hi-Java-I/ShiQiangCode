package com.drstrong.health.im.domain.entity;

import lombok.Data;

import java.util.Date;

/**
 * <p>
 * 会话信息表
 * </p>
 *
 * @author xushaohua
 * @since 2021-10-10
 */
@Data
public class ConsultSession {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    private Long id;

    /**
     * IM会话标识
     */
    private String sessionId;

    /**
     * 账单id
     */
    private Long billId;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 开始时间
     */
    private Date startTime;

    /**
     * 结束时间
     */
    private Date endTime;

    /**
     * 会话关系。0：患者发起；1：医生发起
     */
    private Integer relation;

    /**
     * 消费类型，0：免费；1：收费
     */
    private Integer costType;

    /**
     * 推药标签，0：不含；1：含
     */
    private Integer recomDrugFlag;

    /**
     * 费用，单位：分
     */
    private Integer cost;

    /**
     * 评价状态。0：未评价；1：已评价
     */
    private Integer commentStatus;
}
