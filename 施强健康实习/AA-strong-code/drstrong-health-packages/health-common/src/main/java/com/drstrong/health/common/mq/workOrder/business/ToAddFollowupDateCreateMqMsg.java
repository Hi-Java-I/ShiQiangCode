package com.drstrong.health.common.mq.workOrder.business;

import com.drstrong.health.common.mq.workOrder.base.CommonCreateWorkOrderMqMsg;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 待添加复诊日期工单（创建）
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ToAddFollowupDateCreateMqMsg extends CommonCreateWorkOrderMqMsg {

    @ApiModelProperty("诊疗记录id")
    private String patientDiseaseId;

    @ApiModelProperty("上传诊疗记录用户类型")
    private Integer accountType;

}
