package com.drstrong.health.common.mq;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 医生电话问诊计时mq
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 10:22 2025/11/12
 * @description ：医生电话问诊计时mq
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
public class DoctorPhoneConsultTimerMsg extends BaseMessage {
    /**
     * 问诊id
     */
    private Long cureConsultId;

    /**
     * 通话记录id
     */
    private Long cdrId;

    /**
     * tccc的sessionId
     */
    private String sessionId;

    /**
     * 本次通话计时时长
     */
    private Long callTime;

}
