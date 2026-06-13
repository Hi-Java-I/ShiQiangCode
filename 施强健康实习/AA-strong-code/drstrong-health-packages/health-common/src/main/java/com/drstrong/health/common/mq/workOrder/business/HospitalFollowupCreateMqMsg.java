package com.drstrong.health.common.mq.workOrder.business;

import com.drstrong.health.common.mq.workOrder.base.CommonCreateWorkOrderMqMsg;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 随访任务工单（创建）
 * @Author: xck
 * @Date: 2025/07/01 14:18
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class HospitalFollowupCreateMqMsg extends CommonCreateWorkOrderMqMsg {
    private Long followupPlanDetailId;
    private Long patientPlanId;
    private Long followupPlanId;
    private Long patientInpInfoId;
    private Integer followupSequence;
    private Long orgId;
}