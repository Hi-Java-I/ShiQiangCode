package com.drstrong.health.common.vo.prescription;

import lombok.Data;

@Data
public class PresActivityInfoBO {

    /**
     * 处方id 根据activity_type区分线上线下
     */
    private Long prescriptionId;

    /**
     * 处方类型：0：线上  1：线下
     */
    private Integer prescriptionType;

    /**
     * 处方笺编号
     */
    private String serialNumber;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     *  就诊人ID
     */
    private Long patientProfileId;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 患者姓名
     */
    private String patientName;

    /**
     * 用药周期
     */
    private Integer medicationCycle;

    /**
     * 互联网医院类型 0：无  1：海南  2：桐庐
     */
    private Integer agencyId;

    /**
     *  诊断名字
     */
    private String diagnosisName;
}
