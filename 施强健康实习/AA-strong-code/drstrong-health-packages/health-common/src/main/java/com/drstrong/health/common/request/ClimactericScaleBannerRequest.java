package com.drstrong.health.common.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ClimactericScaleBannerRequest {
    @ApiModelProperty("项目id")
    private Long projectId;

    @ApiModelProperty("机构id")
    private Long orgId;
    @ApiModelProperty("患者Id")
    private Long patientId;
}
