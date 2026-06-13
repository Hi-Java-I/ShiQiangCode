package com.drstrong.health.assistant.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author xushaohua
 * @since 2022-1-5
 */
@Data
@ApiModel("医助私聊请求类")
public class PatientDaChatRequest implements Serializable {

    @ApiModelProperty(value = "工单id", required = true)
    // @NotNull(message = "工单id不能为空")
    private Long workOrderId;

    @ApiModelProperty("患者用户中心id")
    @NotNull(message = "患者用户中心id不能为空")
    private Long ucPatientId;

    @ApiModelProperty("医生用户中心id")
    @NotNull(message = "医生用户中心id不能为空")
    private Long ucDoctorId;

}
