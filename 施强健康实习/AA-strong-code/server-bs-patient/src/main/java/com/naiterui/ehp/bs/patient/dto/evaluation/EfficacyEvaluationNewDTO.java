package com.naiterui.ehp.bs.patient.dto.evaluation;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class EfficacyEvaluationNewDTO {

    /**
     * 随访类型标识：0-医生随访  1-临观随访 2-平台随访  默认传2
     */
    @NotNull(message = "随访类型不能为空：0-医生随访  1-临观随访 2-平台随访")
    private Integer followupType;

    /**
     * im消息id
     */
    @NotNull(message = "消息id不能为空")
    private String msgId;

    /**
     * 随访id
     */
    private Long followUpPlanId;

    /**
     * 随访流程id
     */
    private Long followUpPlanFlowId;

    /**
     * 疗效跟踪卡片ID
     */
    private Long followUpPlanCardId;

    /**
     * 用药计划ID
     */
    private Long medicationScheduleId;

    /**
     * 评价结果
     */
    @NotNull(message = "评价结果不能为空")
    private Integer flowResultStatus;

    /**
     * 患者用户中心id
     */
    // @NotNull(message = "患者id不能为空")
    private Long ucPatientId;

    /**
     * 医生用户中心id
     */
    // @NotNull(message = "医生id不能为空")
    private Long ucDoctorId;

    /**
     * 健管用户中心id
     */
    private Long ucAssistantId;

    /**
     * 私聊群id
     */
    // @NotNull(message = "私聊群id不能为空")
    private String privateGroupId;

    @ApiModelProperty(value = "提交人类型：0-系统  1-患者 2-医生  3-BD 4-健管 5 合作医院 6 cms", required = false)
    private Integer commitAccountType;

    @ApiModelProperty(value = "提交人用户中心ID", required = false)
    private Long commitUserId;

    @ApiModelProperty(value = "提交人姓名", required = false)
    private String commitUserName;

}
