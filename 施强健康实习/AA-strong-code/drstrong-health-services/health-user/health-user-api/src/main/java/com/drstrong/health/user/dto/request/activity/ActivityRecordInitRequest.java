package com.drstrong.health.user.dto.request.activity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
@ApiModel("初始化活动用户关联参数")
public class ActivityRecordInitRequest {

    @ApiModelProperty("活动id")
    @NotNull(message = "projectId is null")
    private Long projectId;

    @ApiModelProperty("机构id")
    @NotNull(message = "orgId is null")
    private Long orgId;

    @ApiModelProperty("量表id")
    @NotNull(message = "scaleId is null")
    private Long scaleId;


}
