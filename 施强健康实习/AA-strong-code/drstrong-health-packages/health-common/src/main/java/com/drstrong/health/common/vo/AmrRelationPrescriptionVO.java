package com.drstrong.health.common.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AmrRelationPrescriptionVO {

    private Long id;

    /**
     * 预病历ID
     */
    private Long advanceMedicalRecordId;

    /**
     * 治疗方案父编号
     */
    private String prescriptionSn;

    /**
     * 发送状态 0：已发送 1：未发送
     */
    private Integer sendState;

    /**
     * 认领状态 0：未认领 1：已认领
     */
    private Integer receiveState;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 医生uc_id
     */
    private Long ucDoctorId;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 患者uc_id
     */
    private Long ucPatientId;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 修改时间
     */
    private LocalDateTime changedAt;
}
