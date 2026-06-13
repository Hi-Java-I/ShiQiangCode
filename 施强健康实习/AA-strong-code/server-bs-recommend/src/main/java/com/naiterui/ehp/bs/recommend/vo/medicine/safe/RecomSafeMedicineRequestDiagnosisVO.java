package com.naiterui.ehp.bs.recommend.vo.medicine.safe;

import java.io.Serializable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 安全用药VO
 * @author wanglin 
 * @since 1.0.0
 */
@ApiModel(value = "RecomSafeMedicineRequestDiagnosisVO")
public class RecomSafeMedicineRequestDiagnosisVO implements Serializable {
      

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -6097676830256889234L;

    /**
     * 疾病ID
     */
    @ApiModelProperty(value = "疾病ID")
    private String key;

    /**
     * 疾病名称
     */
    @ApiModelProperty(value = "疾病名称")
    private String value;
    
    
    
    public String getKey() {
        return key;
    }

    public String getValue() {
        return value;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public RecomSafeMedicineRequestDiagnosisVO() {
        
    }

    public RecomSafeMedicineRequestDiagnosisVO(String key, String value) {
        this.key = key;
        this.value = value;
    }
    
    
    

   

    

 
   
 
}
