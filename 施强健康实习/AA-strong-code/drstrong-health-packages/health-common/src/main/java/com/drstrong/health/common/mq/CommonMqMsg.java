package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CommonMqMsg extends BaseMessage {
    /**
     * 业务id
     */
    private Long businessId;

    /**
     * 扩展属性
     */
    private String ext;

    @Override
    public String getSerialNumber() {
        return String.valueOf(this.businessId);
    }
}
