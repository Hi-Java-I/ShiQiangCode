package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author huangpeng
 * @description MsgReadNotifyMqMsg
 * @since 2024/7/11
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MsgReadNotifyMqMsg extends BaseMessage {

    private Long msgId;

    private Long ucUserId;

    private Integer identityType;
}
