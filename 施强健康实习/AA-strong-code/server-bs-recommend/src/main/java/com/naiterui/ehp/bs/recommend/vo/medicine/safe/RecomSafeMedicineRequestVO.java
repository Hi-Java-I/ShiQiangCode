package com.naiterui.ehp.bs.recommend.vo.medicine.safe;

import java.io.Serializable;
import java.util.List;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 安全用药VO
 * @author wanglin 
 * @since 1.0.0
 */
@ApiModel(value = "RecomSafeMedicineRequestVO")
public class RecomSafeMedicineRequestVO implements Serializable {
      

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -6002974923028892334L;

    /**
     * 患者性别
     */
    @ApiModelProperty(value = "患者性别")
    private String gender;

    /**
     * 患者年龄
     */
    @ApiModelProperty(value = "患者年龄")
    private String age;

    /**
     * 患者年龄单位
     */
    @ApiModelProperty(value = "患者年龄单位[周、个月、岁]")
    private String ageType;

    /** 药品ID列表 */
    @ApiModelProperty(value = "药品ID列表,逗号分隔")
    private List<Long> drugIds;

    /**
     * 患者主诉
     */
    @ApiModelProperty(value = "患者主诉")
    private String symptom;


    /**
     * 诊断列表<code>diagnosis</code>
     */
    @ApiModelProperty(value = "诊断列表", required = true)
    private List<RecomSafeMedicineRequestDiagnosisVO> confirmDiagnosisMap;
    
    
    
    public String getGender() {
        return gender;
    }

    public String getAge() {
        return age;
    }

    public String getAgeType() {
        return ageType;
    }

    public String getSymptom() {
        return symptom;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public void setAge(String age) {
        this.age = age;
    }

    public void setAgeType(String ageType) {
        this.ageType = ageType;
    }

    public void setSymptom(String symptom) {
        this.symptom = symptom;
    }


    public List<RecomSafeMedicineRequestDiagnosisVO> getConfirmDiagnosisMap() {
        return confirmDiagnosisMap;
    }

    public void setConfirmDiagnosisMap(List<RecomSafeMedicineRequestDiagnosisVO> confirmDiagnosisMap) {
        this.confirmDiagnosisMap = confirmDiagnosisMap;
    }

    public List<Long> getDrugIds() {
        return drugIds;
    }

    public void setDrugIds(List<Long> drugIds) {
        this.drugIds = drugIds;
    }

    @Override
    public String toString() {
        return String.format("RecomSafeMedicineRequestVO [gender=%s, age=%s, ageType=%s, drugIds=%s, symptom=%s, confirmDiagnosisMap=%s]", gender, age, ageType, drugIds, symptom, confirmDiagnosisMap);
    }
    
 
}
