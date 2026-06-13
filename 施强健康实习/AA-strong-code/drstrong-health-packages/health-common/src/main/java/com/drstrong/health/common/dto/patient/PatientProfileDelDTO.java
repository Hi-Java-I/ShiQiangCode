package com.drstrong.health.common.dto.patient;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;

@Data
@Accessors(chain = true)
@ApiModel("删除患者就诊人请求体")
public class PatientProfileDelDTO {

    @ApiModelProperty("就诊人ID")
    @NotNull(message = "就诊人ID不能为空")
    private Long patientProfileId;

    @ApiModelProperty("用户中心id 前端不传该参数")
    private Long userId;

    @ApiModelProperty("用户角色 前端不传该参数")
    private Integer role;
}