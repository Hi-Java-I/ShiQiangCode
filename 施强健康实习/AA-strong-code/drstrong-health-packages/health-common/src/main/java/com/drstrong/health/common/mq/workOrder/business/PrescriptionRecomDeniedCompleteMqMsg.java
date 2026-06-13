package com.drstrong.health.common.mq.workOrder.business;

import com.drstrong.health.common.mq.workOrder.base.CommonInvalidWorkOrderMqMsg;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 推荐处方审核未通过工单（完成）
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class PrescriptionRecomDeniedCompleteMqMsg extends CommonInvalidWorkOrderMqMsg {

    @ApiModelProperty("工单流程标题")
    private String processTitle;

    @ApiModelProperty("推荐处方编号")
    private String prescriptionRecomSn;

}
