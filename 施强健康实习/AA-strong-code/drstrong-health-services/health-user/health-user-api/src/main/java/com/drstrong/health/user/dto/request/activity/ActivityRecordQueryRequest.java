package com.drstrong.health.user.dto.request.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class ActivityRecordQueryRequest implements Serializable {

    private static final long serialVersionUID = 2604208069370465216L;

    @ApiModelProperty(value = "患者ID")
    @NotNull(message = "患者ID不能为空")
    private Long patientId;
    @ApiModelProperty(value = "医生ID")
    private Long doctorId;
    @ApiModelProperty(value = "量表id")
    @NotNull(message = "量表id不能为空")
    private Long scaleId;
    @ApiModelProperty(value = "用户类型 1 患者")
    private Integer userType;
    @ApiModelProperty(value = "新旧模版类型 1、新 2旧")
    @NotNull(message = "新旧模版类型不能为空")
    private Integer scaleType;
    @ApiModelProperty(value = "X天内填写")
    @NotNull(message = "天数不能为空")
    private Integer beforeDay;
    @ApiModelProperty(value = "状态")
    private Integer status;
    @ApiModelProperty(value = "项目id")
    private Long projectId;

}
