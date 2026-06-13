package com.drstrong.health.common.mq;

import com.drstrong.health.common.mq.workOrder.base.CommonWorkOrderMqMsg;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 医生接诊拒诊事件工单消息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ToBeReceivedInvalidEventMqMsg extends CommonWorkOrderMqMsg {

    private Long ucDoctorId;

    private Long ucPatientId;

    @Override
    public String getSerialNumber() {
        return String.valueOf(ucDoctorId) + String.valueOf(ucPatientId);
    }
}
