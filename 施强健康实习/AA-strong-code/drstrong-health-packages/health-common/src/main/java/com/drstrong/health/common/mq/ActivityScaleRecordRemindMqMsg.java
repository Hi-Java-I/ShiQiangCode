package com.drstrong.health.common.mq;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 活动量表填写提醒mq消息体
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 14:13 2025/3/18
 * @description ：活动量表填写提醒mq消息体
 */
@Data
@Accessors(chain = true)
public class ActivityScaleRecordRemindMqMsg extends BaseMessage {

    /**
     * 活动量表主键id
     */
    private Long id;

    /**
     * 活动量表填写记录id
     */
    private Long scaleResultId;
}
