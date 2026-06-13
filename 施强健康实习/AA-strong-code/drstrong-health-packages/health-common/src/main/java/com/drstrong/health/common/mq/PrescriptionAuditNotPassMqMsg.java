package com.drstrong.health.common.mq;

import com.drstrong.health.common.mq.workOrder.base.CommonWorkOrderMqMsg;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author huangpeng
 * @description 协定方审核通过工单MQ
 * @since 2024/10/14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionAuditNotPassMqMsg extends CommonWorkOrderMqMsg {

    @ApiModelProperty("协定方审核快照编码")
    private String bussinessSn;

    @ApiModelProperty("协定方编码")
    private String prescriptionSn;

    @ApiModelProperty("协定方名称")
    private String prescriptionName;

    @ApiModelProperty("协定方所属BD归属省总的UserId")
    private Long bdUcUserId;
}
