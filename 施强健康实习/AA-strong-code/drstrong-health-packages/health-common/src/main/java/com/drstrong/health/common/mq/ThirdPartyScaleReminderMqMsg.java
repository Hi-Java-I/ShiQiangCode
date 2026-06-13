package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ThirdPartyScaleReminderMqMsg extends BaseMessage {

    /**
     * 量表id
     */
    private Long id;

    /**
     * 患者ucid
     */
    private Long ucPatientId;
}
