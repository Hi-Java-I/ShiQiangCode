package com.naiterui.ehp.bs.emr.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChecklistDetailDTO implements Serializable {


    @ApiModelProperty(value = "指标列表")
    private List<ChecklistItemDTO> items;

    @ApiModelProperty(value = "检查表单名字")
    private String checklistName;


    @ApiModelProperty(value = "检查表单id")
    private Integer checklistType;



}
