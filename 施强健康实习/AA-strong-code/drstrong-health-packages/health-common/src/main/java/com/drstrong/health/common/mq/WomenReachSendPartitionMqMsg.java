package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 职业女性触达
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WomenReachSendPartitionMqMsg extends BaseMessage {

    /**
     * 发放列表
     */
    private List<WomenReachSendMessageMqMsg> sendMessageMqMsgList;

    /**
     * 发放入参
     */
    private WomenReachRequestMqMsg reachRequestMqMsg;

    /**
     * 发放批次
     */
    private Integer sendPartitionNum;

    @Override
    public String getSerialNumber() {
        return null;
    }
}
