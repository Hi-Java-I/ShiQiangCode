package com.drstrong.health.im.domain.message;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @description: 图片消息结构体
 * @author: xushaohua
 * @date: 2021-8-23
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AudioMessage extends BaseMessage {

    /**
     * 大小
     */
    private Long file_length;

    /**
     * 名称
     */
    private String filename;

    /**
     * 语音时间（单位：秒）
     */
    private Long length;

    /**
     * 密钥
     */
    private String secret;

    /**
     * 链接
     */
    private String url;
}
