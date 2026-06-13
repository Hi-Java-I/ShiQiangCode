/**
 *
 */
package com.naiterui.ehp.bs.cms.modules.user.entity;

import java.io.Serializable;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 咨询会话表
 * @since 2.0.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("consult_session")
public class ConsultSession implements Serializable {

    private static final long serialVersionUID = -132211746066995011L;
    /**
     * 主键：<code>id</code>
     */
    private Long id;
    /**
     * 咨询会话id：<code>sessionId</code>
     */
    private String sessionId;
    /**
     * 账单id：<code>billId</code>
     */
    private Long billId;
    /**
     * 医生id：<code>doctorId</code>
     */
    private Long doctorId;
    /**
     * 患者id：<code>patientId</code>
     */
    private Long patientId;
    /**
     * 开始时间：<code>startTime</code>
     */
    private Date startTime;
    /**
     * 结束时间：<code>endTime</code>
     */
    private Date endTime;
    /**
     * 会话关系。0：患者发起；1：医生发起：<code>realtion</code>
     */
    private Integer relation;
    /**
     * 消费类型，0：免费；1：收费：<code>costType</code>
     */
    private Integer costType;
    /**
     * 推药标签，0：不含；1：含：<code>recomDrugFlag</code>
     */
    private Integer recomDrugFlag;
    /**
     * 费用，单位：分：<code>cost</code>
     */
    private Integer cost;

    /**
     * 评价状态。0：未评价；1：已评价：<code>commnetStatus</code>
     */
    private Integer commnetStatus;

}