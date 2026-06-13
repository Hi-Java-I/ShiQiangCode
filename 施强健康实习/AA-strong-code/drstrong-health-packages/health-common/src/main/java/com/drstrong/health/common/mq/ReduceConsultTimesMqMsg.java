package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReduceConsultTimesMqMsg extends BaseMessage {

    /**
     * 问诊id
     */
    private Long consultId;

    /**
     * 剩余问诊次数
     */
    private Long remainTimes;

    @Builder.Default
    private Boolean sendImMsg = Boolean.FALSE;

    @Override
    public String getSerialNumber() {
        return String.valueOf(this.consultId);
    }
}
