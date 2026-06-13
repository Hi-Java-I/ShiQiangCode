package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 事件行为触发mq消息
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 14:48 2025/2/6
 * @description ：事件行为触发mq消息
 */
@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class EventActionTriggerMqMsg extends BaseMessage {

    /**
     * 埋点记录id
     */
    private Long businessEventRecordId;
}
