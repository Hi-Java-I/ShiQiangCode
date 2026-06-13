package com.naiterui.ehp.bs.cms.modules.activity.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.util.List;


@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ActivityCyclePlanDTO {

    @ApiModelProperty(value = "最小用药周期 闭区间")
    @NotNull(message = "最小用药周期不能为空")
    private Integer medicationCycleBegin;

    @ApiModelProperty(value = "最大用药周期 闭区间")
    @NotNull(message = "最大用药周期不能为空")
    private Integer medicationCycleEnd;

    @ApiModelProperty(value = "临观具体计划项列表")
    List<ActivityCyclePlanItemDTO> activityCyclePlanItemList;

}