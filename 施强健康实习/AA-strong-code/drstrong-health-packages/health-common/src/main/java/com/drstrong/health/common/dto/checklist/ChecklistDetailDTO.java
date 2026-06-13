package com.drstrong.health.common.dto.checklist;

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
public class ChecklistDetailDTO implements Serializable {


    @ApiModelProperty(value = "指标列表")
    private List<ChecklistItemDTO> items;

    @ApiModelProperty(value = "检查表单名字")
    private String checklistName;


    @ApiModelProperty(value = "检查表单id")
    private Integer checklistType;



}
