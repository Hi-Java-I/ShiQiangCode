package com.drstrong.health.assistant.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author zzw
 * @since 2023/2/6
 */
@Data
@ApiModel("发送疗效跟踪消息卡片")
public class PushEfficacyTrackingRequest {

    @ApiModelProperty(value = "医助用户中心Id", hidden = true)
    private Long ucAssistantId;

    @ApiModelProperty(value = "患者用户中心Id", required = true)
    @NotNull(message = "患者用户中心Id不能为空")
    private Long ucPatientId;

    @ApiModelProperty(value = "医生用户中心Id", required = true)
    @NotNull(message = "医生用户中心Id不能为空")
    private Long ucDoctorId;

    /**
     * 随访id
     */
    @ApiModelProperty(value = "随访id", required = true)
    @NotNull(message = "随访idId不能为空")
    private Long followUpPlanId;

    /**
     * 随访阶段id
     */
    @ApiModelProperty(value = "随访阶段id", required = true)
    @NotNull(message = "随访阶段id不能为空")
    private Long followUpPlanFlowId;

    @ApiModelProperty(value = "群聊ID", required = true)
    private String groupId;
}
