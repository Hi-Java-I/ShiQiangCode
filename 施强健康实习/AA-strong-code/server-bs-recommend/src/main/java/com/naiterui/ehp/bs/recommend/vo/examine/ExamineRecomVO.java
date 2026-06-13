package com.naiterui.ehp.bs.recommend.vo.examine;

import java.util.List;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@ApiModel(value = "检查单详情", description = "检查单详情")
public class ExamineRecomVO {

    /**
     * 检查申请单ID
     */
    @ApiModelProperty(value = "推荐ID", example = "1")
    private Long id;

    /**
     * 检查申请单抬头
     */
    @ApiModelProperty(value = "检查申请单抬头", example = "互联网医院检查申请单")
    private String title;

    /**
     * 检查申请单编号
     */
    @ApiModelProperty(value = "检查申请单编号", example = "DC000127102034123")
    private String serialNumber;

    /**
     * 患者ID
     */
    @ApiModelProperty(value = "患者ID", required = true, example = "123")
    private Long patientId;

    /**
     * 推荐时间
     */
    @ApiModelProperty(value = "推荐时间", example = "1508471654000")
    private Long recomTime;

    /**
     * 医生名称：<code>doctorName</code>
     */
    @ApiModelProperty(value = "医生名称", example = "医生名称")
    private String doctorName;

    /**
     * 患者姓名
     */
    @ApiModelProperty(value = "患者姓名", required = true, example = "患者名称")
    private String patientName;

    /**
     * 患者年龄
     */
    @ApiModelProperty(value = "患者年龄", required = true, example = "24")
    private Integer patientAge;

    /**
     * 患者年龄单位
     */
    @ApiModelProperty(value = "患者年龄单位[周、个月、岁]")
    private String patientAgeUnit;

    /**
     * 患者性别
     */
    @ApiModelProperty(value = "患者性别(0.女 1.男)", required = true, example = "1")
    private Integer patientGender;

    /**
     * 既往病史：<code>anamnesis</code>
     */
    @ApiModelProperty(value = "既往病史", required = true, example = "无")
    private String anamnesis;

    /**
     * 病例及体征：<code>symptoms</code>
     */
    @ApiModelProperty(value = "病例及体征", required = true, example = "说话不利索")
    private String symptoms;

    /**
     * 相关检查结果：<code>relatedExamine</code>
     */
    @ApiModelProperty(value = "相关检查结果", required = true, example = "无")
    private String relatedExamine;

    /**
     * 临床诊断：<code>diagnosis</code>
     */
    @ApiModelProperty(value = "临床诊断信息", required = true)
    private String diagnosis;

    /**
     * 医室
     */
    @ApiModelProperty(value = "科室", example = "心脑血管科")
    private String departmentName;

    /**
     * 检查项详情：<code>examineItems</code>
     */
    @ApiModelProperty(value = "检查项详情", required = true)
    private List<ExamineRecomItemVO> item;

    public String getTitle() {
        return this.title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSerialNumber() {
        return this.serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public Long getPatientId() {
        return this.patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public Long getRecomTime() {
        return this.recomTime;
    }

    public void setRecomTime(Long recomTime) {
        this.recomTime = recomTime;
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

    public Integer getPatientGender() {
        return this.patientGender;
    }

    public void setPatientGender(Integer patientGender) {
        this.patientGender = patientGender;
    }

    public String getAnamnesis() {
        return this.anamnesis;
    }

    public void setAnamnesis(String anamnesis) {
        this.anamnesis = anamnesis;
    }

    public String getSymptoms() {
        return this.symptoms;
    }

    public void setSymptoms(String symptoms) {
        this.symptoms = symptoms;
    }

    public String getRelatedExamine() {
        return this.relatedExamine;
    }

    public void setRelatedExamine(String relatedExamine) {
        this.relatedExamine = relatedExamine;
    }

    public String getDiagnosis() {
        return this.diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getDepartmentName() {
        return this.departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public List<ExamineRecomItemVO> getItem() {
        return this.item;
    }

    public void setItem(List<ExamineRecomItemVO> item) {
        this.item = item;
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDoctorName() {
        return this.doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getPatientAgeUnit() {
        return this.patientAgeUnit;
    }

    public void setPatientAgeUnit(String patientAgeUnit) {
        this.patientAgeUnit = patientAgeUnit;
    }

}
