package com.drstrong.health.message.tccc.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author lx
 * @date 2023/2/1 10:27
 */
@Data
@ApiModel("通话前保存通话业务信息Request")
public class CdrSaveRequest {

    @ApiModelProperty(value = "患者Id不能为空", required = true)
    @NotNull(message = "患者Id不能为空")
    private Long patientId;

    @ApiModelProperty(value = "医生Id不能为空", required = true)
    @NotNull(message = "医生Id不能为空")
    private Long doctorId;

    @ApiModelProperty(value = "患者手机号", required = false)
    private String phone;
}
