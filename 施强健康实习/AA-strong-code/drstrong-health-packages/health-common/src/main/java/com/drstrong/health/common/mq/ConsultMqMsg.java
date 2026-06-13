package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ConsultMqMsg extends BaseMessage {

    /**
     * 推荐ID
     */
    private Long recomId;

    private String recomSerialNumber;

    private Integer recomType;

    @Override
    public String getSerialNumber() {
        return String.valueOf(this.recomId);
    }
}
