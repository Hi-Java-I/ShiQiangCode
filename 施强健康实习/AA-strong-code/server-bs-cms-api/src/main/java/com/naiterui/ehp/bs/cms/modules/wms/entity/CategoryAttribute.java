package com.naiterui.ehp.bs.cms.modules.wms.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("p_category_attribute")
@ApiModel(description = "分类属性")
public class CategoryAttribute extends BaseEntity {
	
    private static final long serialVersionUID = 1L;
    
    /**
     * 规格属性
     */
    public static final Integer ATTR_TYPE_SPECIFICATION = 1;
    /**
     * 特有属性
     */
    public static final Integer ATTR_TYPE_DISTINCTIVE = 2;

    @ApiModelProperty(value = "属性键")
    private String attributeKey;

    @ApiModelProperty(value = "属性名称")
    private String attributeName;
    
    @ApiModelProperty(value = "属性类型：1-规格属性，2-特有属性")
    private Integer attributeType;
    
    @ApiModelProperty(value = "表单类型：1-文本，2-单选，3-多选，4-日期")
    private Integer formType;
    
    @ApiModelProperty(value = "属性值选项列表，以逗号分隔（单选和多选才有）")
    private String attributeOptions;
    
}
