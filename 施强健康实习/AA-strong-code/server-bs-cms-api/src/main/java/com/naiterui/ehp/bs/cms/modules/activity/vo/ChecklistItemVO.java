package com.naiterui.ehp.bs.cms.modules.activity.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 随访量表问题选项表
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChecklistItemVO implements Serializable {
    private static final long serialVersionUID = -6012191842571L;

    @ApiModelProperty(value = "指标ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long  itemId;
    
    @ApiModelProperty(value = "指标名称")
    private String itemName;

    @ApiModelProperty(value = "问题类型: 1整数，2小数，3日期，4单行文本，5 多行文本 6 单选框")
    private Integer itemType;
    
    @ApiModelProperty(value = "问题选项列表（（填写时不设置 ））")
    private List<ChecklistItemOptionVO> options;
    
    @ApiModelProperty(value = "选项下标（填写时设置 ）")
    private Integer valueSort;
    
    @ApiModelProperty(value = "答案详情（填写时设置 ）")
    private String  valueDetail;

    @ApiModelProperty(value = "答案详情带单位")
    private String valueDetailUnit;

    @ApiModelProperty(value = "指标单位")
    private String itemUnit;

    @ApiModelProperty(value = "是否必填 0 否 1是")
    private String requiredFlag;




}