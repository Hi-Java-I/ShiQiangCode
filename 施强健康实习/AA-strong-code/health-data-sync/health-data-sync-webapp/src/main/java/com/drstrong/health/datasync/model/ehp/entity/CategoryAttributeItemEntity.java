package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("p_category_attribute_item")
@ApiModel(description = "分类属性项")
public class CategoryAttributeItemEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 规格属性
     */
    public static final Integer ATTR_TYPE_SPECIFICATION = 1;
    /**
     * 特有属性
     */
    public static final Integer ATTR_TYPE_DISTINCTIVE = 2;

    private Long id;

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

    @ApiModelProperty("分类ID")
    private Long categoryId;

    @ApiModelProperty("分类属性ID")
    private Long attributeId;

    @ApiModelProperty(value = "是否必填：0-非必填，1-必填")
    private Integer required = 0;

    @ApiModelProperty(value = "排序号")
    private Integer orderNumber = 0;

}
