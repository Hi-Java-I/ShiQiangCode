package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author huangpeng
 * @description MsgReadNotifyDelayMqMsg
 * @since 2025/05/22
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MsgReadNotifyDelayMqMsg extends BaseMessage {

    /**
     * 消息已读
     */
    @Builder.Default
    private Boolean msgRead = Boolean.FALSE;

    /**
     * 消息撤回
     */
    @Builder.Default
    private Boolean msgWithdraw = Boolean.FALSE;

    private Long msgId;

    private Long ucUserId;

    private Integer identityType;
}
