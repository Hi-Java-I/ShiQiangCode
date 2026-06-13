package com.naiterui.ehp.bs.cms.modules.evaluation.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Data
@ApiModel
public class UpdateEvaluationSwitchDTO {

    @ApiModelProperty("医生用户中心id")
    @NotNull(message = "医生用户中心id不能为空")
    private Long ucDoctorId;

    @ApiModelProperty("操作类型：2 锦旗  3 评价")
    @NotNull(message = "操作类型不能为空")
    @Max(value = 3, message = "操作类型不正确 暂时只支持2和3")
    @Min(value = 2, message = "操作类型不正确 暂时只支持2和3")
    private Integer switchType;

    @ApiModelProperty("0 关闭 1 打开  默认为打开")
    @NotNull(message = "操作行为不能为空")
    @Max(value = 1, message = "状态不正确 暂时只支持0和1")
    @Min(value = 0, message = "状态不正确 暂时只支持0和1")
    private Integer switchStatus;

}
