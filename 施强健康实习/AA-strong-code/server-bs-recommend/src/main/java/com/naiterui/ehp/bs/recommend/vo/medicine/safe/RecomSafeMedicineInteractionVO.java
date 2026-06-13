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
@ApiModel(value = "RecomSafeMedicineInteractionVO")
public class RecomSafeMedicineInteractionVO implements Serializable {
      

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -60074923020521984L;

    
    /**
     * 药品列表
     */
    @ApiModelProperty(value = "药品列表")
    private List<RecomSafeMedicineInteractionDrugVO> drugList;
    
    /**
     * 药品名称列表
     */
    @ApiModelProperty(value = "药品名称列表")
    private List<String> drugCommonNames;

    
    /**
     * 描述
     */
    @ApiModelProperty(value = "描述")
    private String description;
    
    /**
     * grade
     */
    private Integer grade;

  
    public List<String> getDrugCommonNames() {
        return drugCommonNames;
    }

    public void setDrugCommonNames(List<String> drugCommonNames) {
        this.drugCommonNames = drugCommonNames;
    }

    public Integer getGrade() {
        return grade;
    }

    public void setGrade(Integer grade) {
        this.grade = grade;
    }

    

    public List<RecomSafeMedicineInteractionDrugVO> getDrugList() {
        return drugList;
    }

    public void setDrugList(List<RecomSafeMedicineInteractionDrugVO> drugList) {
        this.drugList = drugList;
    }

    public String getDescription() {
        return description;
    }


    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return String.format("RecomSafeMedicineInteractionVO [drugList=%s, drugCommonNames=%s, description=%s, grade=%s]", drugList, drugCommonNames, description, grade);
    }

    

   
    
    
    



    
   
 
}
