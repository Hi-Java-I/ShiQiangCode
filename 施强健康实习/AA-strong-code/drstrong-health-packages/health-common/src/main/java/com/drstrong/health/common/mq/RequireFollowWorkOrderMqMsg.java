package com.drstrong.health.common.mq;

import com.drstrong.health.common.dto.doctorassistant.CureReserveBdWorkOrderListDTO;
import com.drstrong.health.common.mq.workOrder.base.CommonCreateWorkOrderMqMsg;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 需求跟踪工单创建mq
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequireFollowWorkOrderMqMsg extends CommonCreateWorkOrderMqMsg {

    @ApiModelProperty(value = "导诊群id")
    private String guideConsultGroupId;

    @ApiModelProperty(value = "工单文案")
    private String workOrderTask;

    @Override
    public String getSerialNumber() {
        return null;
    }
}
