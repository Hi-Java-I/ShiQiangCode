package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 疗效反馈卡片消息体
 * @Author: zsy
 * @Date: 2024/11/11 10:40
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SendFollowFeedbackMqMsg extends BaseMessage {

    private Long ucDoctorId;

    private Long ucPatientId;

    private Long followUpPlanCardId;

    private Long medicationScheduleId;

    private String prescriptionSerialNumber;


    @Override
    public String getSerialNumber() {
        return null;
    }
}
