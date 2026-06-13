package com.drstrong.health.common.mq;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ConsultCureMqMsg extends BaseMessage {
    /**
     * 问诊id
     */
    private Long consultId;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 确认记录ID
     */
    private Long confirmRecordId;

    @Override
    public String getSerialNumber() {
        return String.valueOf(this.consultId);
    }
}
