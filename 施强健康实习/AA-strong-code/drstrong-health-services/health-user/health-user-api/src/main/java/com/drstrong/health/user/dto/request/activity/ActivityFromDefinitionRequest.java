package com.drstrong.health.user.dto.request.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ActivityFromDefinitionRequest {

    @ApiModelProperty("项目code")
    private String projectCode;

    @ApiModelProperty("机构id")
    private Long orgId;
}
