package com.naiterui.ehp.bs.recommend.vo.medicine.safe;

import java.io.Serializable;
import java.util.List;

import io.swagger.annotations.ApiModelProperty;


/**
 * 调用安全用药接口的参数对象
 * @author wanglin 
 * @since 1.0.0
 */
public class RecomSafeDosageParamVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -6060029749020523334L;


    /**
     * 患者ID
     */
    @ApiModelProperty(value = "患者ID")
    private Long patientId;


    /**
     * 药品列表
     */
    @ApiModelProperty(value = "药品列表")
    private List<RecomSafeItemParamVO> items;


    public Long getPatientId() {
        return patientId;
    }


    public List<RecomSafeItemParamVO> getItems() {
        return items;
    }


    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }


    public void setItems(List<RecomSafeItemParamVO> items) {
        this.items = items;
    }


    @Override
    public String toString() {
        return String.format("RecomSafeDosageParamVO [patientId=%s, items=%s]", patientId, items);
    }
   

 

   



    

}
