package com.drstrong.health.assistant.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class EfficacyEvaluationNewBO {

    /**
     * 随访类型标识：0-医生随访  1-临观随访 2-平台随访
     */
    private Integer followupType;

    /**
     * im消息id
     */
    private Long msgId;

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
     * 评价结果queryAllocateInfo
     */
    private Integer flowResultStatus;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 健管用户中心id
     */
    private Long ucAssistantId;

    /**
     * 私聊群id
     */
    private String privateGroupId;

    @ApiModelProperty(value = "提交人类型：0-系统  1-患者 2-医生  3-BD 4-健管 5 合作医院 6 cms", required = true)
    private Integer commitAccountType;

    @ApiModelProperty(value = "提交人用户中心ID", required = true)
    private Long commitUserId;

    @ApiModelProperty(value = "提交人姓名", required = true)
    private String commitUserName;

}
