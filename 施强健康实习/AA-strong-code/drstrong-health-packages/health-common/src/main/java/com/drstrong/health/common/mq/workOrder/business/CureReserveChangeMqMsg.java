package com.drstrong.health.common.mq.workOrder.business;

import com.drstrong.health.common.mq.workOrder.base.CommonCreateWorkOrderMqMsg;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * @ClassName CureReserveChangeMqMsg
 * @Description
 * @Author xuchenkang
 * @Date 2024/8/19 17:12
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CureReserveChangeMqMsg extends CommonCreateWorkOrderMqMsg {
    @ApiModelProperty("工单id")
    private Long workOrderId;

    @ApiModelProperty("预约单id")
    private Long cureReserveId;

    @ApiModelProperty("预约单变更类型 1:取消 2:核销")
    private Integer changeType;

    @ApiModelProperty("操作人")
    private Long userId;

    @ApiModelProperty("角色")
    private Integer role;

    /****************************************专门为复诊提醒工单质检场景设置的参数，注意使用情况 ****************************************/
    @ApiModelProperty(value = "是否取消自动完成/失效工单逻辑")
    private Boolean completeOrInvalidWorkOrder = Boolean.TRUE;
}
