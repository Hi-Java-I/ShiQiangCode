package com.drstrong.health.common.mq.support;

import com.drstrong.health.common.mq.BaseMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MedicationRequireMqMsg extends BaseMessage {

    /**
     * 续访申请id
     */
    private Long requireId;

    @Override
    public String getSerialNumber() {
        return String.valueOf(this.requireId);
    }
}
