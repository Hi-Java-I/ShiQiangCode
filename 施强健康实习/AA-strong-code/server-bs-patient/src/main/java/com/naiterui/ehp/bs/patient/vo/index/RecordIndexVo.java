package com.naiterui.ehp.bs.patient.vo.index;

import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.naiterui.ehp.bs.patient.utils.CustomJsonDateDeserializer;

public class RecordIndexVo {
    /** 来源医生 */
    public static final int DR = 0;
    /** 来源患者 */
    public static final int PT = 1;
    /**
     * 备注用户--患者：<code>RECORD_TYPE_PATIENT</code>
     */
    public static final int RECORD_TYPE_PATIENT = 1;

    /**
     * 备注用户--手机联系人：<code>RECORD_TYPE_CONTACTS</code>
     */
    public static final int RECORD_TYPE_CONTACTS = 2;
    /** ID号 */
    public String uuid;
    /** 医生ID */
    public Long doctorId;
    /** 医生ID */
    public String doctorName;
    /** 患者ID */
    public Long patientId;
    /** 医院 */
    public String hospital;
    public Integer hospitalId;
    /** 科室 */
    public String department;
    public Integer departmentId;
    /** 创建时间 */
    public Date createdAt;
    /** 更改时间 */
    public Date changedAt;
    /** 描述 */
    public String record;
    /** 图片 */
    public List<RecordPictureIndexVo> pictures;
    /** 归属 */
    public int source;
    /** 用户类型（1：患者,2：手机联系人） */
    public Integer userType;

    public RecordIndexVo() {

    }

    public RecordIndexVo(String uuid, List<RecordPictureIndexVo> pictures, Date createdAt) {
        this.uuid = uuid;
        this.pictures = pictures;
        this.createdAt = createdAt;
    }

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

    @JsonDeserialize(using = CustomJsonDateDeserializer.class)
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

    @Override
    public String toString() {
        return "RecordIndexVo [uuid=" + uuid + ", doctorId=" + doctorId + ", doctorName=" + doctorName + ", patientId=" + patientId + ", hospital="
                + hospital + ", hospitalId=" + hospitalId + ", department=" + department + ", departmentId=" + departmentId + ", createdAt="
                + createdAt + ", changedAt=" + changedAt + ", record=" + record + ", pictures=" + pictures + ", source=" + source + ", userType="
                + userType + "]";
    }

}
