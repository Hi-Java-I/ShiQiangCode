package com.drstrong.health.user.dto.request.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class ActivityManageInfoRequest {

    @ApiModelProperty("项目id")
    @NotNull(message = "projectId is null")
    private Long projectId;

    @ApiModelProperty("机构id")
    private Long orgId;
}
