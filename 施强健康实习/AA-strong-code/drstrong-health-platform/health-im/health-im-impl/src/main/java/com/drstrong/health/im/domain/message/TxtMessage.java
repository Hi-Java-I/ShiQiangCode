package com.drstrong.health.im.domain.message;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @description: 文本消息结构体
 * @author: xushaohua
 * @date: 2021-8-23
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class TxtMessage extends BaseMessage {

    /**
     * 消息体
     */
    private String msg;
}
