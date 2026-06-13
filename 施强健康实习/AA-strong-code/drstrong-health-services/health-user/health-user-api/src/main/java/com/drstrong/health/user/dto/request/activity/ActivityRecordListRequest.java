package com.drstrong.health.user.dto.request.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ActivityRecordListRequest {

    @ApiModelProperty("项目id")
    private Long projectId;

    @ApiModelProperty("机构id")
    private Long orgId;

    @ApiModelProperty("量表id")
    private Long scaleId;

    @ApiModelProperty("量表结果id")
    private Long scaleResultId;

    @ApiModelProperty("平台用户类型")
    private Integer userType;

    @ApiModelProperty("平台用户中心id")
    private Long ucUserId;

    @ApiModelProperty("量表填写状态 0未填写 1已填写")
    private Integer scaleStatus;

    @ApiModelProperty("患者Id")
    private Long patientId;
}
