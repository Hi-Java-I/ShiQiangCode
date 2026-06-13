package com.naiterui.ehp.bs.recommend.vo.medicine.safe;

import java.io.Serializable;
import java.util.List;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 安全用量VO
 * @author wanglin 
 * @since 1.0.0
 */
@ApiModel(value = "RecomSafeDosageItemVO")
public class RecomSafeDosageItemVO implements Serializable {
      

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -600297672320523834L;

    public RecomSafeDosageItemVO() {
        super();     
    }
    

    /**
     * 药品名称
     */
    @ApiModelProperty(value = "药品名称")
    private List<RecomSafeDosageMedicineVO> items;
    
    /**
     * 描述
     */
    @ApiModelProperty(value = "描述")
    private String description;
    

    public List<RecomSafeDosageMedicineVO> getItems() {
        return items;
    }


    public void setItems(List<RecomSafeDosageMedicineVO> items) {
        this.items = items;
    }


    public String getDescription() {
        return description;
    }


    public void setDescription(String description) {
        this.description = description;
    }


    @Override
    public String toString() {
        return String.format("RecomSafeDosageItemVO [items=%s, description=%s]", items, description);
    }

   
    
    
 

    
   
 
}
