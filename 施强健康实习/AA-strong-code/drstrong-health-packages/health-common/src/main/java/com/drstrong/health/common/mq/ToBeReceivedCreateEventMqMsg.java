package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 待接诊创建事件工单消息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ToBeReceivedCreateEventMqMsg extends BaseMessage {

    private Long ucDoctorId;

    private Long ucPatientId;

    private Long consultId;

    /**
     * 是否免费：0是、1否
     */
    private Integer freeType;

    @Override
    public String getSerialNumber() {
        return String.valueOf(consultId);
    }
}
