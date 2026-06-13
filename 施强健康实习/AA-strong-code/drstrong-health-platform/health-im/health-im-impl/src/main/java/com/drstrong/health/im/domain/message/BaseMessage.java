package com.drstrong.health.im.domain.message;

import lombok.Data;

import java.io.Serializable;

/**
 * @description: 文本消息结构体
 * @author: xushaohua
 * @date: 2021-8-23
 */
@Data
public class BaseMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 消息类型
     */
    private String type;
}
