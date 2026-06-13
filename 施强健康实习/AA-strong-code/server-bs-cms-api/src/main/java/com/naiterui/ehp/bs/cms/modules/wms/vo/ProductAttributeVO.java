package com.naiterui.ehp.bs.cms.modules.wms.vo;

import java.util.List;
import java.util.Map;

import com.naiterui.ehp.bs.cms.modules.wms.entity.CategoryAttributeItem;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ApiModel(description = "商品属性数据")
public class ProductAttributeVO extends CategoryAttributeItem {
	
	private static final long serialVersionUID = 1L;
	
    @ApiModelProperty("商品ID")
    private Long productId;
    
    @ApiModelProperty("分类属性项ID")
    private Long attributeItemId;
    
    @ApiModelProperty(value = "属性值")
    private String attributeValue;
    
    @ApiModelProperty(value = "属性值选项列表")
    private List<Map<String, Object>> options;
    
}
