package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * 疗效反馈消息卡片
 * @Author: zsy
 * @Date: 2024/11/6 15:29
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EfficacyFeedbackMessage implements ImMessage {

    @ApiModelProperty(value = "随访类型标识：0-医生随访  1-临观随访 2-平台随访",required = true)
    private Integer followupType;

    /**
     * 随访计划ID
     */
    private Long followUpPlanId;

    /**
     * 随访计划流程ID
     */
    private Long followUpPlanFlowId;

    /**
     * 疗效反馈结果状态 0：初始状态 1:用药中 2:治愈 4:无效 5:有效
     */
    private Integer flowFeedbackResultStatus;

    /**
     * 用药结束时间
     */
    private LocalDate medicationEndDate;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 医助用户中心id
     */
    private Long ucAssistantId;

    /**
     * 群id
     */
    private String groupId;

    /**
     * 私聊群id
     */
    private String privateGroupId;

    /**
     * 疗效跟踪卡片ID
     */
    private Long followUpPlanCardId;

    /**
     * 用药计划ID
     */
    private Long medicationScheduleId;
}
