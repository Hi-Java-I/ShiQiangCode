/**
 * 
 */
package com.naiterui.ehp.bs.recommend.vo;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author He Qiang
 * @since 1.0.0
 */
public class DrugDetailsVO {

    /**
     * 患者ID
     */
    @ApiModelProperty(value = "患者ID")
    private Long patientId;

    /**
     * 姓名：<code>name</code>
     */
    @ApiModelProperty(value = "患者姓名")
    private String name;

    /**
     * 性别：<code>gender</code>
     */
    @ApiModelProperty(value = "患者性别")
    private Integer gender;
    /**
     * 年龄：<code>age</code>
     */
    @ApiModelProperty(value = "患者年龄")
    private Integer age;

    /** 患者年龄单位 */
    @ApiModelProperty(value = "患者年龄单位[周、个月、岁]")
    private String patientAgeUnit;

    @ApiModelProperty(value = "推荐用药详情")
    private CrmRecomMedicationVO drug;

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public CrmRecomMedicationVO getDrug() {
        return drug;
    }

    public void setDrug(CrmRecomMedicationVO drug) {
        this.drug = drug;
    }

    public String getPatientAgeUnit() {
        return patientAgeUnit;
    }

    public void setPatientAgeUnit(String patientAgeUnit) {
        this.patientAgeUnit = patientAgeUnit;
    }

}
