package com.naiterui.ehp.bs.emr.vo.checklist;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author: zkp
 * @date: 2021/9/6
 */

@Data
public class ChecklistItemOptionVO {

    /**
     * 表单ID
     */
    @ApiModelProperty(value = "表单推送ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long checklistId;
    /**
     * 指标ID
     */
    @ApiModelProperty(value = "指标ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long itemId;
    /**
     * 选项排序
     */
    @ApiModelProperty(value = "选项排序")
    private Integer optionSort;
    /**
     * 选项内容
     */
    @ApiModelProperty(value = "选项内容")
    private String optionContent;

    /**
     * 选项内容带单位
     */
    @ApiModelProperty(value = "选项内容带单位")
    private String optionContentUnit;

}
