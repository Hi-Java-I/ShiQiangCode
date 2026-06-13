package com.drstrong.health.third.party.model.route.mq;

import com.drstrong.health.common.mq.BaseMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author qiaojie
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ThirdPartyMappingMqMsg extends BaseMessage {

    private String callbackType;
    private String businessId;
    private String env;
    private String targetEnv;

    @Override
    public String getSerialNumber() {
        return this.callbackType + this.businessId + this.env;
    }
}
