package com.drstrong.health.common.vo.fullcourseservices;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class DiseaseCourseCycleResponse implements Serializable {

    private Long id;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * BD的Id
     */
    private Long bdId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 全病程周期状态：0-进行中，1-已结束
     *
     * @see CycleStatusEnum
     */
    private Integer cycleStatus;

    /**
     * 周期开始时间
     */
    private LocalDateTime cycleStartTime;

    /**
     * 周期结束时间
     */
    private LocalDateTime cycleEndTime;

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
