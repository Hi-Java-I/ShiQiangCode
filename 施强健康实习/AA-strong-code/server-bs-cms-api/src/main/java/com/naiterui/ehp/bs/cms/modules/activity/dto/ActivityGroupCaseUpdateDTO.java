package com.naiterui.ehp.bs.cms.modules.activity.dto;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;


@Data
public class ActivityGroupCaseUpdateDTO {

    @ApiModelProperty(value = "临观分组详情Id", required = true)
    @NotNull(message = "临观分组详情Id不能为空")
    private Long activityGroupDetailId;

    @ApiModelProperty(value = "病例状态：0-有效  1-无效  2-待判定", required = true)
    @NotNull(message = "病例状态不能为空")
    @Max(value = 2, message = "病例状态 参数异常")
    @Min(value = 0, message = "病例状态 参数异常")
    private Integer caseStatus;

}