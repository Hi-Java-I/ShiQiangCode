package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PrescriptionMqMsg extends BaseMessage {

    /**
     * 处方id
     */
    private Long recomId;

    private Integer recomType;

    @Override
    public String getSerialNumber() {
        return String.valueOf(this.recomId);
    }
}
