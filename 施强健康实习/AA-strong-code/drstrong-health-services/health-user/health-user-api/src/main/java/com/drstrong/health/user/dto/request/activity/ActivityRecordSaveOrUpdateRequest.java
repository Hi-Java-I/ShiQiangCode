package com.drstrong.health.user.dto.request.activity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
@ApiModel("保存活动用户关联参数")
public class ActivityRecordSaveOrUpdateRequest {

    @ApiModelProperty("活动id")
    @NotNull(message = "projectId is null")
    private Long projectId;

    @ApiModelProperty("机构id")
    @NotNull(message = "orgId is null")
    private Long orgId;

    @ApiModelProperty("量表id")
    @NotNull(message = "scaleId is null")
    private Long scaleId;

    @ApiModelProperty("量表结果id")
    @NotNull(message = "scaleResultId is null")
    private Long scaleResultId;

    @ApiModelProperty("医生ucID")
    private Long ucDoctorId;

}
