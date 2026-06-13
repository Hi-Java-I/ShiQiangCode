package com.drstrong.health.common.mq.workOrder.business;

import com.drstrong.health.common.mq.workOrder.base.CommonInvalidWorkOrderMqMsg;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 待添加复诊日期工单（失效）
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ToAddFollowupDateInvalidEventMqMsg extends CommonInvalidWorkOrderMqMsg {

    @ApiModelProperty("诊疗记录id")
    private String patientDiseaseId;

}
