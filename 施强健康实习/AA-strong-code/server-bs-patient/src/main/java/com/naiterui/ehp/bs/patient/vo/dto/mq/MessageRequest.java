package com.naiterui.ehp.bs.patient.vo.dto.mq;

import com.drstrong.health.common.mq.BaseMessage;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class MessageRequest {
    private String topic;
    private String tag;
    private BaseMessage message;
}