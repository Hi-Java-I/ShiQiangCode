package com.naiterui.ehp.bs.cms.modules.activity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 检查表单详情数据
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChecklistDetailVO implements Serializable {


    @ApiModelProperty(value = "指标列表")
    private List<ChecklistItemVO> items;

    @ApiModelProperty(value = "检查表单名字")
    private String checklistName;


    @ApiModelProperty(value = "检查表单类别")
    private Integer checklistType;




}
