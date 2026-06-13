package com.drstrong.health.im.domain.message;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @description: 文本消息结构体
 * @author: xushaohua
 * @date: 2021-8-23
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CustomMessage<E> extends BaseMessage {

    /**
     * 业务类型
     */
    private String customEvent;

    /**
     * 业务类型
     */
    private List<E> customExts;
}
