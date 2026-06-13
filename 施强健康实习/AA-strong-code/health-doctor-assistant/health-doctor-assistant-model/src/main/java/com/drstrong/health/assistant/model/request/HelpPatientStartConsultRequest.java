package com.drstrong.health.assistant.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author liping
 * @since 2022/5/28
 */
@Data
@ApiModel("导诊导医请求实体类")
public class HelpPatientStartConsultRequest {

    @ApiModelProperty(value = "是否发送门诊病历 0：不发送，1：发送", required = true)
    @NotNull(message = "是否发送门诊病历不能为空")
    private Integer isSendRecord;

    @ApiModelProperty(value = "医助用户中心Id", hidden = true)
    private Long ucAssistantId;

    @ApiModelProperty(value = "患者用户中心Id", required = true)
    @NotNull(message = "患者用户中心Id不能为空")
    private Long ucPatientId;

    @ApiModelProperty(value = "医生用户中心Id", required = true)
    @NotNull(message = "医生用户中心Id不能为空")
    private Long ucDoctorId;

    @ApiModelProperty(value = "群聊ID", required = true)
    @NotNull(message = "群聊ID不能为空")
    private String groupId;

    @ApiModelProperty(value = "就医记录id")
    private String patientDiseaseId;

}
