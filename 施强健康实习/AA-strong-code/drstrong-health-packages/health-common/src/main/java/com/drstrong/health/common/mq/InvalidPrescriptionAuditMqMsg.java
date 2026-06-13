package com.drstrong.health.common.mq;

import com.drstrong.health.common.mq.workOrder.base.CommonWorkOrderMqMsg;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author huangpeng
 * @description 协定方审核工单失效MQ
 * @since 2024/10/14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvalidPrescriptionAuditMqMsg extends CommonWorkOrderMqMsg {

    public static final String PRESCRIPTION_DELETE_INVALID_LOG = "协定方删除，工单失效";

    public static final String BD_MODIFY_INVALIDLOG = "发生换绑，工单失效";

    public static final String DOCTOR_MODIFY_INVALIDLOG = "协定方更换绑定医生，工单失效";

    @ApiModelProperty("协定方编码")
    private List<String> prescriptionSnList;

    @ApiModelProperty("失效对应的工单日志")
    private String invalidLog;

}
