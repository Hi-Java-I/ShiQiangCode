package com.naiterui.ehp.bs.cms.modules.activity.dto;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;


@Data
public class ActivityGroupRemoveDTO {

    @ApiModelProperty(value = "临观分组详情Id", required = true)
    @NotNull(message = "临观分组详情Id不能为空")
    private Long activityGroupDetailId;

}