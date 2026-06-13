package com.naiterui.ehp.bs.recommend.vo;

import java.util.Date;

/**
 * 推荐用药处方信息
 * @author wangchuan
 * @Date 2017年7月28日
 * @since V2.9.0
 */
public class MedicationRecomInfoVO {
    /** 推荐ID */
    private Long recommendId;
    /** 医生姓名 */
    private String doctorName;
    /** 患者姓名 */
    private String patientName;
    /** 患者年龄 */
    private Integer patientAge;
    /** 患者性别 */
    private Integer patientGender;
    /** 医生备案医院ID */
    private Long recordHospitalId;
    /** 医生科室 */
    private String departmentName;
    /** 医生电子签名时间 */
    private Date doctorSignTime;
    /** 药师姓名 */
    private String pharmacistName;
    /** 药师电子签名时间 */
    private Date pharmacistSignTime;
    /** B2C处方提示 */
    private String tips;

    public Long getRecommendId() {
        return recommendId;
    }

    public void setRecommendId(Long recommendId) {
        this.recommendId = recommendId;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public Integer getPatientAge() {
        return patientAge;
    }

    public void setPatientAge(Integer patientAge) {
        this.patientAge = patientAge;
    }

    public Integer getPatientGender() {
        return patientGender;
    }

    public void setPatientGender(Integer patientGender) {
        this.patientGender = patientGender;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public Date getDoctorSignTime() {
        return doctorSignTime;
    }

    public void setDoctorSignTime(Date doctorSignTime) {
        this.doctorSignTime = doctorSignTime;
    }

    public String getPharmacistName() {
        return pharmacistName;
    }

    public void setPharmacistName(String pharmacistName) {
        this.pharmacistName = pharmacistName;
    }

    public String getTips() {
        return tips;
    }

    public void setTips(String tips) {
        this.tips = tips;
    }

    public Long getRecordHospitalId() {
        return recordHospitalId;
    }

    public void setRecordHospitalId(Long recordHospitalId) {
        this.recordHospitalId = recordHospitalId;
    }

    public Date getPharmacistSignTime() {
        return pharmacistSignTime;
    }

    public void setPharmacistSignTime(Date pharmacistSignTime) {
        this.pharmacistSignTime = pharmacistSignTime;
    }
}
