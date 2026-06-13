package com.drstrong.health.common.mq.workOrder.business;

import com.drstrong.health.common.mq.workOrder.base.CommonCreateWorkOrderMqMsg;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 有效扫码工单（创建）
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class EffectiveScanCodeCreateMqMsg extends CommonCreateWorkOrderMqMsg {

    /**
     * 复诊预约单id
     */
    private Long cureReserveId;

    /**
     * 触发场景类型：1-扫码，2-问诊，3-上传诊疗记录，4-续方
     */
    private Integer businessSource;

    /**
     * 业务触发人类型
     */
    private Integer businessCreateAccountType;

}
