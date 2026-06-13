package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 疗效跟踪卡片消息体
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SendNewFollowEventMqMsg extends BaseMessage {

    private Long ucDoctorId;

    private Long ucPatientId;

    private Long followUpPlanCardId;

    private Long medicationScheduleId;

    private String serialNumbers;


    @Override
    public String getSerialNumber() {
        return null;
    }
}
