package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ConsultOrderMqMsg extends BaseMessage {

    /**
     * 订单ID
     */
    private Long id;

    @Override
    public String getSerialNumber() {
        return String.valueOf(this.id);
    }
}
