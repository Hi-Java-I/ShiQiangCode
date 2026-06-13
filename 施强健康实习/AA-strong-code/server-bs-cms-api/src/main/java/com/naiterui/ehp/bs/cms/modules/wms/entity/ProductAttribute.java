package com.naiterui.ehp.bs.cms.modules.wms.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("p_product_attribute")
@ApiModel(description = "商品属性")
public class ProductAttribute extends BaseEntity {
	
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("商品ID")
    private Long productId;
    
    @ApiModelProperty("分类属性项ID")
    private Long attributeItemId;
    
    @ApiModelProperty(value = "属性值")
    private String attributeValue;
    
}
