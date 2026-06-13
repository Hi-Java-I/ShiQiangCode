package com.naiterui.ehp.bs.recommend.vo.prescription;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 推药处方笺VO
 * @Description

 * @version 2017年7月21日 by wangchuan
 */
@ApiModel(value = "PrescriptionVO", description = "推药处方笺VO")
public class PrescriptionVO {

    /** 一键续方类型：处方单 */
    public static final Integer REPEAT_TYPE_RECOM = 1;
    /** 一键续方类型：求药单 */
    public static final Integer REPEAT_TYPE_REQUIRE = 2;



    /** 处方笺抬头 */
    @ApiModelProperty(value = "处方笺抬头")
    private String title;

    /** 处方笺编号 */
    @ApiModelProperty(value = "处方笺编号")
    private String serialNumber;

    /** 推荐时间 */
    @ApiModelProperty(value = "推荐时间")
    private Long recomTime;

    /** 患者姓名 */
    @ApiModelProperty(value = "患者id")
    private Long patientId;

    /** 患者姓名 */
    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    /** 患者年龄 */
    @ApiModelProperty(value = "患者年龄")
    private Integer patientAge;

    /** 患者年龄单位 */
    @ApiModelProperty(value = "患者年龄单位[周、个月、岁]")
    private String patientAgeUnit;

    /** 患者性别：0.女 1.男 */
    @ApiModelProperty(value = "患者性别：0.女 1.男")
    private Integer patientGender;

    /** 医生科室 */
    @ApiModelProperty(value = "医生科室")
    private String departmentName;

    /** 医生姓名 */
    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    /** 药师姓名 */
    @ApiModelProperty(value = "药师姓名")
    private String pharmacistName;

    /** 有效期描述 */
    @ApiModelProperty(value = "有效期描述")
    private String expireDesc;
    /**
     * 续方来源
     */
    @ApiModelProperty(value = "续方来源【医生端V3.4.0-新增】")
    private Long originRecom;


    @ApiModelProperty(value = "患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty(value = "医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "处方ID")
    private Long prescriptionId;

    /**
     * 主诉
     */
    @ApiModelProperty(value = "主诉")
    private String mainComplaint;


    public String getMainComplaint() {
        return mainComplaint;
    }

    public void setMainComplaint(String mainComplaint) {
        this.mainComplaint = mainComplaint;
    }

    public Long getPrescriptionId() {
        return prescriptionId;
    }

    public void setPrescriptionId(Long prescriptionId) {
        this.prescriptionId = prescriptionId;
    }
    public Long getUcPatientId() {
        return ucPatientId;
    }

    public void setUcPatientId(Long ucPatientId) {
        this.ucPatientId = ucPatientId;
    }

    public Long getUcDoctorId() {
        return ucDoctorId;
    }

    public void setUcDoctorId(Long ucDoctorId) {
        this.ucDoctorId = ucDoctorId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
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

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getPharmacistName() {
        return pharmacistName;
    }

    public void setPharmacistName(String pharmacistName) {
        this.pharmacistName = pharmacistName;
    }

    public String getExpireDesc() {
        return expireDesc;
    }

    public void setExpireDesc(String expireDesc) {
        this.expireDesc = expireDesc;
    }

    public String getDepartmentName() {
        return departmentName;
    }


    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public Long getOriginRecom() {
        return originRecom;
    }

    public void setOriginRecom(Long originRecom) {
        this.originRecom = originRecom;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public Long getRecomTime() {
        return recomTime;
    }

    public void setRecomTime(Long recomTime) {
        this.recomTime = recomTime;
    }

    public Integer getPatientGender() {
        return patientGender;
    }

    public void setPatientGender(Integer patientGender) {
        this.patientGender = patientGender;
    }

    public String getPatientAgeUnit() {
        return patientAgeUnit;
    }

    public void setPatientAgeUnit(String patientAgeUnit) {
        this.patientAgeUnit = patientAgeUnit;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }
}
