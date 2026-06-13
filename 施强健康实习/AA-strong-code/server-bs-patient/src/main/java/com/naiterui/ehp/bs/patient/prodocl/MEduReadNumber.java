package com.naiterui.ehp.bs.patient.prodocl;

import java.util.Date;

/**
 * 医生宣教患者阅读人数记录
 * @since 2.16
 */
public class MEduReadNumber {

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 宣教ID
     */
    private Long eduId;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 创建时间
     */
    private Date createTime;

    public MEduReadNumber() {
        super();
    }

    public MEduReadNumber(Long patientId, Long eduId, Long doctorId) {
        super();
        this.patientId = patientId;
        this.eduId = eduId;
        this.doctorId = doctorId;
    }

    public MEduReadNumber(Long patientId, Long eduId, Long doctorId, Date createTime) {
        super();
        this.patientId = patientId;
        this.eduId = eduId;
        this.doctorId = doctorId;
        this.createTime = createTime;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public Long getEduId() {
        return eduId;
    }

    public void setEduId(Long eduId) {
        this.eduId = eduId;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

}
