package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 有效扫码工单（校验）
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EffectiveScanCodeCreateCheckMqMsg extends BaseMessage {

    /**
     * 业务触发人类型
     */
    private Integer businessCreateAccountType;

    /**
     * 业务来源
     */
    private Integer businessSource;

    /**
     * 业务来源id
     */
    private String businessSourceId;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 业务行为发生时间
     */
    private Date businessDate;

}
