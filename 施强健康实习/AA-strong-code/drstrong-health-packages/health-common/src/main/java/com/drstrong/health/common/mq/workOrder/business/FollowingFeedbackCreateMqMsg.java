package com.drstrong.health.common.mq.workOrder.business;

import com.drstrong.health.common.mq.workOrder.base.CommonCreateWorkOrderMqMsg;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 疗效反馈工单（创建）
 * @Author: zsy
 * @Date: 2024/11/6 14:18
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FollowingFeedbackCreateMqMsg extends CommonCreateWorkOrderMqMsg {
    @ApiModelProperty("用药周期id")
    private String patientMedicationScheduleId;
    @ApiModelProperty("处方编号")
    private String recommendSerialNumber;
    @ApiModelProperty("处方id")
    private Long prescriptionId;
    @ApiModelProperty("随访计划id")
    private Long followUpPlanId;
    @ApiModelProperty("生成反馈次数")
    private Integer feedbackNumber;
    @ApiModelProperty("评价无效的卡片id")
    private Long badFollowUpPlanCardId;
}