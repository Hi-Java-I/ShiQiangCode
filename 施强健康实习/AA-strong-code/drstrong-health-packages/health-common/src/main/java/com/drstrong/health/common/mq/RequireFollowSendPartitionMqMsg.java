package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 需求跟踪消息创建mq
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequireFollowSendPartitionMqMsg extends BaseMessage {

    /**
     * 发放列表
     */
    private List<RequireFollowSendMessageMqMsg> sendMessageMqMsgList;

    /**
     * 发放批次
     */
    private Integer sendPartitionNum;

    @Override
    public String getSerialNumber() {
        return null;
    }
}
