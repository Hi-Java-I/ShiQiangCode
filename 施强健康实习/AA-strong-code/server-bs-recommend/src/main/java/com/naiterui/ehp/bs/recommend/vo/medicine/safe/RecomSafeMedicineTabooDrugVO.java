package com.naiterui.ehp.bs.recommend.vo.medicine.safe;

import java.io.Serializable;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 安全用药VO
 * @author wanglin 
 * @since 1.0.0
 */
@ApiModel(value = "RecomSafeMedicineTabooDrugVO")
public class RecomSafeMedicineTabooDrugVO implements Serializable {
      

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -600297671020523334L;

    
    /**
     * 药品名称
     */
    @ApiModelProperty(value = "药品名称")
    private String drugCommonName;
    
    /**
     * 描述
     */
    @ApiModelProperty(value = "描述")
    private String description;
    
    private Long drugGuid;
    
    /**
     * grade
     */
    private Integer grade;
  

    public Long getDrugGuid() {
        return drugGuid;
    }

    public void setDrugGuid(Long drugGuid) {
        this.drugGuid = drugGuid;
    }

    public Integer getGrade() {
        return grade;
    }

    public void setGrade(Integer grade) {
        this.grade = grade;
    }

    public String getDrugCommonName() {
        return drugCommonName;
    }

    public String getDescription() {
        return description;
    }

    public void setDrugCommonName(String drugCommonName) {
        this.drugCommonName = drugCommonName;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return String.format("RecomSafeMedicineTabooDrugVO [drugCommonName=%s, description=%s, grade=%s]", drugCommonName, description, grade);
    }

    
    



    
   
 
}
