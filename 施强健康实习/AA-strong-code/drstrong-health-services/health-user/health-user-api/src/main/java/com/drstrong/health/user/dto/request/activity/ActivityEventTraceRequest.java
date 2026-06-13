package com.drstrong.health.user.dto.request.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ActivityEventTraceRequest {

    @ApiModelProperty("事件枚举1.打开短信链接 2.查看科普")
    private Integer activityTraceType;

    @ApiModelProperty("项目code")
    private String projectCode;

    @ApiModelProperty("机构id")
    private Long orgId;

    @ApiModelProperty("患者ucUserId")
    private Long ucPatientId;

    @ApiModelProperty("量表模板id")
    private Long scaleId;
}
