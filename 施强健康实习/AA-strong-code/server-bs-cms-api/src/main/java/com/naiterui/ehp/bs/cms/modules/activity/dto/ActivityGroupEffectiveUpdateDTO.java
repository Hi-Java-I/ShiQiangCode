package com.naiterui.ehp.bs.cms.modules.activity.dto;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;


@Data
public class ActivityGroupEffectiveUpdateDTO {

    @ApiModelProperty(value = "临观分组详情Id", required = true)
    @NotNull(message = "临观分组详情Id不能为空")
    private Long activityGroupDetailId;

    @ApiModelProperty(value = "入组符合：0-已入组，1-未符合入组，2-待判定", required = true)
    @NotNull(message = "入组符合不能为空")
    @Max(value = 2, message = "入组符合 参数异常")
    @Min(value = 0, message = "入组符合 参数异常")
    private Integer effectiveStatus;

}