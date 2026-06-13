package com.naiterui.ehp.bs.recommend.vo.examine;

import com.naiterui.ehp.bs.recommend.vo.LimitConfigVO;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 检查申请单初始化信息
 *
 * @author mudou
 * @since 2.12.0
 */
@ApiModel(value = "检查申请单初始化信息", description = "检查申请单初始化信息")
public class ExamineRecomInitVO {

    /**
     * 检查申请单抬头
     */
    @ApiModelProperty(value = "检查申请单抬头", example = "互联网医院检查申请单")
    private String title;

    /**
     * 检查申请单编号
     */
    @ApiModelProperty(value = "检查申请单编号", example = "E0000127102034123")
    private String serialNumber;

    /**
     * 推荐时间
     */
    @ApiModelProperty(value = "推荐时间", example = "1508471654000")
    private Long recomTime;

    /**
     * 患者姓名
     */
    @ApiModelProperty(value = "患者姓名", example = "患者")
    private String patientName;

    /**
     * 患者年龄
     */
    @ApiModelProperty(value = "患者年龄", example = "24")
    private Integer patientAge;

    /**
     * 患者年龄单位
     */
    @ApiModelProperty(value = "患者年龄单位[周、个月、岁]")
    private String patientAgeUnit;

    /**
     * 患者性别：0.女 1.男
     */
    @ApiModelProperty(value = "患者性别：0.女 1.男", example = "1")
    private Integer patientGender;

    /**
     * 医室
     */
    @ApiModelProperty(value = "科室", example = "心脑血管科")
    private String departmentName;

    /**
     * 医师
     */
    @ApiModelProperty(value = "医师", example = "医生")
    private String doctorName;

    /**
     * 既往病史输入限制
     */
    @ApiModelProperty(value = "既往病史输入限制")
    private LimitConfigVO anamnesisLimit;

    /**
     * 相关检查结果输入限制
     */
    @ApiModelProperty(value = "相关检查结果输入限制")
    private LimitConfigVO relatedExamineLimit;

    /**
     * 病例及体征输入限制
     */
    @ApiModelProperty(value = "病例及体征输入限制")
    private LimitConfigVO symptomsLimit;

    public ExamineRecomInitVO() {
        super();
    }

    public ExamineRecomInitVO(String title, String serialNumber, Long recomTime, String patientName, Integer patientAge, Integer patientGender,
                              String departmentName, String doctorName) {
        super();
        this.title = title;
        this.serialNumber = serialNumber;
        this.recomTime = recomTime;
        this.patientName = patientName;
        this.patientAge = patientAge;
        this.patientGender = patientGender;
        this.departmentName = departmentName;
        this.doctorName = doctorName;
    }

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

    public String getDepartmentName() {
        return this.departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getDoctorName() {
        return this.doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public LimitConfigVO getAnamnesisLimit() {
        return this.anamnesisLimit;
    }

    public void setAnamnesisLimit(LimitConfigVO anamnesisLimit) {
        this.anamnesisLimit = anamnesisLimit;
    }

    public LimitConfigVO getRelatedExamineLimit() {
        return this.relatedExamineLimit;
    }

    public void setRelatedExamineLimit(LimitConfigVO relatedExamineLimit) {
        this.relatedExamineLimit = relatedExamineLimit;
    }

    public LimitConfigVO getSymptomsLimit() {
        return this.symptomsLimit;
    }

    public void setSymptomsLimit(LimitConfigVO symptomsLimit) {
        this.symptomsLimit = symptomsLimit;
    }

    public String getPatientAgeUnit() {
        return this.patientAgeUnit;
    }

    public void setPatientAgeUnit(String patientAgeUnit) {
        this.patientAgeUnit = patientAgeUnit;
    }
}
