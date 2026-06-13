package com.naiterui.ehp.bs.recommend.vo.medicine.safe;

import java.io.Serializable;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 安全用药VO
 * @author wanglin 
 * @since 1.0.0
 */
@ApiModel(value = "RecomSafeMedicineInteractionDrugVO")
public class RecomSafeMedicineInteractionDrugVO implements Serializable {
      

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -6002974923020521984L;

    
    
    /**
     * 药品名称
     */
    @ApiModelProperty(value = "药品名称")
    private String drugCommonName;
    
    
    private Long drugGuid;
    
    
    
    
    public RecomSafeMedicineInteractionDrugVO(String drugCommonName, Long drugGuid) {
        super();
        this.drugCommonName = drugCommonName;
        this.drugGuid = drugGuid;
    }

    public String getDrugCommonName() {
        return drugCommonName;
    }

    public Long getDrugGuid() {
        return drugGuid;
    }


    public void setDrugCommonName(String drugCommonName) {
        this.drugCommonName = drugCommonName;
    }

    public void setDrugGuid(Long drugGuid) {
        this.drugGuid = drugGuid;
    }


    @Override
    public String toString() {
        return String.format("RecomSafeMedicineInteractionDrugVO [drugCommonName=%s, drugGuid=%s]", drugCommonName, drugGuid);
    }





   
   
    
    
    



    
   
 
}
