/**
 *
 */
package com.naiterui.ehp.bs.recommend.vo.dto;

import java.util.List;

import com.naiterui.ehp.bs.recommend.vo.param.RecomItemParamVO;

/**
 * ODC处方DTO
 *
 * @author guoyongxiang
 * @since 2.9.0
 */
public class OdcPrescriptionDTO {

    /**
     * 推荐ID
     */
    private Long recommId;
    /**
     * 医生ID
     */
    private Long doctorId;
    /**
     * 医生姓名
     */
    private String doctorName;
    /**
     * 医生科室
     */
    private String departmentName;
    /**
     * 患者unionId
     */
    private String patientUnionId;
    /**
     * 患者ID
     */
    private Long patientId;
    /**
     * 患者姓名
     */
    private String patientName;
    /**
     * 患者年龄
     */
    private Integer patientAge;
    /**
     * 处方患者姓名
     */
    private String prescriptionPatientName;
    /**
     * 处方患者年龄
     */
    private Integer prescriptionPatientAge;
    /**
     * 处方年龄单位
     */
    private String prescriptionPatientAgeUnit;
    /**
     * 处方患者性别
     */
    private Integer prescriptionPatientGender;
    /**
     * 备案状态
     */
    private Integer recordStatus;
    /**
     * 备案医院名称
     */
    private String recordHospitalName;
    /**
     * 诊断信息
     */
    private String diagnosis;
    /**
     * 药品列表
     */
    private List<RecomItemParamVO> items;

    public Long getRecommId() {
        return this.recommId;
    }

    public void setRecommId(Long recommId) {
        this.recommId = recommId;
    }

    public Long getDoctorId() {
        return this.doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getDoctorName() {
        return this.doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getDepartmentName() {
        return this.departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getPatientUnionId() {
        return this.patientUnionId;
    }

    public void setPatientUnionId(String patientUnionId) {
        this.patientUnionId = patientUnionId;
    }

    public Long getPatientId() {
        return this.patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getPatientName() {
        return this.patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public Integer getPatientAge() {
        return this.patientAge;
    }

    public void setPatientAge(Integer patientAge) {
        this.patientAge = patientAge;
    }

    public String getPrescriptionPatientName() {
        return this.prescriptionPatientName;
    }

    public void setPrescriptionPatientName(String prescriptionPatientName) {
        this.prescriptionPatientName = prescriptionPatientName;
    }

    public Integer getPrescriptionPatientAge() {
        return this.prescriptionPatientAge;
    }

    public void setPrescriptionPatientAge(Integer prescriptionPatientAge) {
        this.prescriptionPatientAge = prescriptionPatientAge;
    }

    public String getPrescriptionPatientAgeUnit() {
        return this.prescriptionPatientAgeUnit;
    }

    public void setPrescriptionPatientAgeUnit(String prescriptionPatientAgeUnit) {
        this.prescriptionPatientAgeUnit = prescriptionPatientAgeUnit;
    }

    public Integer getPrescriptionPatientGender() {
        return this.prescriptionPatientGender;
    }

    public void setPrescriptionPatientGender(Integer prescriptionPatientGender) {
        this.prescriptionPatientGender = prescriptionPatientGender;
    }

    public Integer getRecordStatus() {
        return this.recordStatus;
    }

    public void setRecordStatus(Integer recordStatus) {
        this.recordStatus = recordStatus;
    }

    public String getRecordHospitalName() {
        return this.recordHospitalName;
    }

    public void setRecordHospitalName(String recordHospitalName) {
        this.recordHospitalName = recordHospitalName;
    }

    public String getDiagnosis() {
        return this.diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public List<RecomItemParamVO> getItems() {
        return this.items;
    }

    public void setItems(List<RecomItemParamVO> items) {
        this.items = items;
    }


    @Override
    public String toString() {
        return "OdcPrescriptionDTO{" +
                "recommId=" + this.recommId +
                ", doctorId=" + this.doctorId +
                ", doctorName='" + this.doctorName + '\'' +
                ", departmentName='" + this.departmentName + '\'' +
                ", patientUnionId='" + this.patientUnionId + '\'' +
                ", patientId=" + this.patientId +
                ", patientName='" + this.patientName + '\'' +
                ", patientAge=" + this.patientAge +
                ", prescriptionPatientName='" + this.prescriptionPatientName + '\'' +
                ", prescriptionPatientAge=" + this.prescriptionPatientAge +
                ", prescriptionPatientAgeUnit='" + this.prescriptionPatientAgeUnit + '\'' +
                ", prescriptionPatientGender=" + this.prescriptionPatientGender +
                ", recordStatus=" + this.recordStatus +
                ", recordHospitalName='" + this.recordHospitalName + '\'' +
                ", diagnosis='" + this.diagnosis + '\'' +
                ", items=" + this.items +
                '}';
    }
}