package com.drstrong.health.common.mq;

import com.drstrong.health.common.mq.workOrder.base.CommonWorkOrderMqMsg;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author huangpeng
 * @description 协定方待审核工单完成MQ
 * @since 2024/10/18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompletePrescriptionAuditMqMsg extends CommonWorkOrderMqMsg {

    public static final String AUDIT_BD_PASS_COMPLETE_LOG = "协定方审核状态变为待医生审核，工单完成";

    public static final String AUDIT_NOT_PASS_COMPLETE_LOG = "协定方审核状态变为审核不通过，工单完成";

    @ApiModelProperty("协定方编码")
    private String prescriptionSn;

    @ApiModelProperty("完成对应的工单日志")
    private String completeLog;

}
