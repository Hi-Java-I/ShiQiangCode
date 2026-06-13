package com.drstrong.health.user.dto.request.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class ActivityRecordInfoRequest {

    @ApiModelProperty("项目id")
    @NotNull(message = "projectId is null")
    private Long projectId;
    @ApiModelProperty("患者id")
    private Long patientId;
    @ApiModelProperty("机构id")
    @NotNull(message = "orgId is null")
    private Long orgId;

    @ApiModelProperty("量表id")
    @NotNull(message = "scaleId is null")
    private Long scaleId;

    /**
     * 用户类型 AccountTypeEnum
     */
    private Integer userType;

    @ApiModelProperty("量表结果id")
    private Long scaleResultId;

    @ApiModelProperty("平台用户中心id")
    private Long ucUserId;

    @ApiModelProperty("页码")
    private Integer pageNum = 1;

    @ApiModelProperty("每页条数")
    private Integer pageSize = 10;

    @ApiModelProperty("量表阶段")
    private Integer phase;

}
