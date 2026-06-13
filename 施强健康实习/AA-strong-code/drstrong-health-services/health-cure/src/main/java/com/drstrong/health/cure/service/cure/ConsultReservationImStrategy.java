package com.drstrong.health.cure.service.cure;


import com.drstrong.health.cure.dto.ConsultReservationMessageRequest;

public interface ConsultReservationImStrategy {

    /**
     * 发送咨询预约消息
     *
     * @param request
     */
    void sendConsultReservationMessage(ConsultReservationMessageRequest request);
}
