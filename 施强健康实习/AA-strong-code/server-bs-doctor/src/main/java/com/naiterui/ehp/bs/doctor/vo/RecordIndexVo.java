package com.naiterui.ehp.bs.doctor.vo;

import java.util.Date;
import java.util.List;

public class RecordIndexVo {
    /** 来源医生 */
    public static final int DR = 0;
    /** 来源患者 */
    public static final int PT = 1;
    /** 系统处方 */
    public static final int SYS = 2;
    /** 微信 */
    public static final int WX = 1;
    /** 手机 */
    public static final int PHONE = 2;

    public String uuid;

    public Long doctorId;

    public String doctorName;

    public Long patientId;

    public Integer hospitalId;

    public String hospital;

    public Integer departmentId;

    public String department;

    public Date createdAt;

    public Date changedAt;

    public String record;

    public List<RecordPictureIndexVo> pictures;

    public int source;

    public Integer userType;

    public Long recommandId;

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getHospital() {
        return hospital;
    }

    public void setHospital(String hospital) {
        this.hospital = hospital;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(Date changedAt) {
        this.changedAt = changedAt;
    }

    public String getRecord() {
        return record;
    }

    public void setRecord(String record) {
        this.record = record;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public List<RecordPictureIndexVo> getPictures() {
        return pictures;
    }

    public void setPictures(List<RecordPictureIndexVo> pictures) {
        this.pictures = pictures;
    }

    public int getSource() {
        return source;
    }

    public void setSource(int source) {
        this.source = source;
    }

    public Integer getUserType() {
        return userType;
    }

    public void setUserType(Integer userType) {
        this.userType = userType;
    }

    public Integer getHospitalId() {
        return hospitalId;
    }

    public void setHospitalId(Integer hospitalId) {
        this.hospitalId = hospitalId;
    }

    public Integer getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Integer departmentId) {
        this.departmentId = departmentId;
    }

    public Long getRecommandId() {
        return recommandId;
    }

    public void setRecommandId(Long recommandId) {
        this.recommandId = recommandId;
    }

    @Override
    public String toString() {
        return "RecordIndexVo [uuid=" + uuid + ", doctorId=" + doctorId + ", doctorName=" + doctorName + ", patientId=" + patientId + ", hospitalId="
                + hospitalId + ", hospital=" + hospital + ", departmentId=" + departmentId + ", department=" + department + ", createdAt="
                + createdAt + ", changedAt=" + changedAt + ", record=" + record + ", pictures=" + pictures + ", source=" + source + ", userType="
                + userType + ", recommandId=" + recommandId + "]";
    }

}
