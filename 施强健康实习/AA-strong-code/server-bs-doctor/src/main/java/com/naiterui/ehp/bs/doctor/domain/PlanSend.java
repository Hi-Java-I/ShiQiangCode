package com.naiterui.ehp.bs.doctor.domain;

import static javax.persistence.GenerationType.IDENTITY;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 计划推送记录
 */
@Data
@Entity
@Table(name = "dr_plan_send")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PlanSend {

    /** 类型：计划 */
    public static final int PLAN_SEND_TYPE_PLAN = 1;
    /** 类型：问卷 */
    public static final int PLAN_SEND_TYPE_SURVEY = 2;
    /** 类型：随访量表 */
    public static final int PLAN_SEND_TYPE_SURVEY_NEW = 3;

    @Id
    @GeneratedValue(strategy = IDENTITY)
    @Column(name = "id", unique = true, nullable = false)
    private Long id;
    @Column(name = "doctor_id")
    private Long doctorId;
    @Column(name = "patient_id")
    private Long patientId;
    @Column(name = "plan_id")
    private Long planId;

    @Column(name = "session_id")
    private Long sessionId;
    @Column(name = "survey_id")
    private Long surveyId;
    @Column(name = "type")
    private Integer type;
    @Column(name = "uc_doctor_id")
    private Long ucDoctorId = 0L;
    @Column(name = "uc_patient_id")
    private Long ucPatientId = 0L;



    @Column(name = "created_at")
    private Date createdAt;

    /**
     * 创建人
     */
    @Column(name = "created_by")
    private String createdBy;

    /**
     * 修改人
     */
    @Column(name = "changed_by")
    private String changedBy;

    /**
     * 修改时间
     */
    @Column(name = "changed_at")
    private Date changedAt;

    /**
     * 乐观锁
     */
    @Version
    private Integer version;
}
