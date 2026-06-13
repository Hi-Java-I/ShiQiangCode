package com.drstrong.health.common.mq;

import com.drstrong.health.common.mq.support.IMqMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liping
 * @since 2022/6/6
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendPatientDiseaseMqMsg extends BaseMessage {

    /**
     * 问诊id
     */
    private Long consultId;

    /**
     * 群聊id
     */
    private String groupId;

    @Override
    public String getSerialNumber() {
        return this.consultId + this.groupId;
    }
}
