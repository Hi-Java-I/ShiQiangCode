package com.naiterui.ehp.bs.cms.modules.wms.vo;

import java.util.List;
import java.util.Map;

import com.naiterui.ehp.bs.cms.modules.wms.entity.CategoryAttributeItem;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@ApiModel(description = "分类属性项VO")
public class CategoryAttributeItemVO extends CategoryAttributeItem {
	
    private static final long serialVersionUID = 1L;
    
    @ApiModelProperty(value = "属性值选项列表，以逗号分隔（单选和多选才有）")
    private List<Map<String, Object>> options;
    
}
