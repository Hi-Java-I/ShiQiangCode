package com.naiterui.ehp.bs.cms.modules.wms.entity;

import com.baomidou.mybatisplus.annotation.TableName;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("p_category_attribute_item")
@ApiModel(description = "分类属性项")
public class CategoryAttributeItem extends CategoryAttribute {
	
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("分类ID")
    private Long categoryId;
    
    @ApiModelProperty("分类属性ID")
    private Long attributeId;
    
    @ApiModelProperty(value = "是否必填：0-非必填，1-必填")
    private Integer required = 0;
    
    @ApiModelProperty(value = "排序号")
    private Integer orderNumber = 0;
    
}
