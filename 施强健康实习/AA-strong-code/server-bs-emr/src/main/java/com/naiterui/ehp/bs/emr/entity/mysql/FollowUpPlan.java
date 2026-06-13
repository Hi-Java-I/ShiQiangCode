package com.naiterui.ehp.bs.emr.entity.mysql;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * <p>
 * 随访计划表
 * </p>
 *
 * @author xushaohua
 * @since 2022-03-29
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class FollowUpPlan extends BaseEntity {

    private static final long serialVersionUID = 1L;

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
     * 计划状态 0：未开始 1：进行中 2：已结束  3: 已取消
     */
    private Integer planStatus;

    /**
     * 计划开始时间
     */
    private Date beginTime;

    /**
     * 计划结束时间
     */
    private Date endTime;

}
