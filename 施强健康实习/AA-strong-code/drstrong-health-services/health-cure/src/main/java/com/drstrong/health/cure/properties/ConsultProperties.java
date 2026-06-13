package com.drstrong.health.cure.properties;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Data
@Slf4j
public class ConsultProperties {

    /**
     * 赠送咨询消息条数
     */
    @Value("${consult.gift.consultation.message.times:2}")
    private String giftConsultationMessageTimes;


    /**
     * 赠送咨询消息时长
     */
    @Value("${consult.gift.consultation.message.duration:24}")
    private Integer giftConsultationMessageDuration;

}
