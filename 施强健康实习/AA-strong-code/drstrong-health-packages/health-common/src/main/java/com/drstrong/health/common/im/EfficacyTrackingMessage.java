package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 疗效跟踪消息卡片
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EfficacyTrackingMessage implements ImMessage {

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
     * 随访结果状态 0：初始状态 1：很好，2：良好，3：一般，4：不好，5：无回复
     */
    private Integer flowResultStatus;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 医生姓名
     */
    private String doctorName;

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

    /**
     * 用药结束时间(在原基础上已处理)
     */
    private Date endTime;

    /**
     * 处方序列号
     */
    private String serialNumbers;

    /**
     * 实际用药结束时间
     */
    private String medicationEndDate;
}
