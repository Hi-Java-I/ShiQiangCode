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
public class FileMessage extends BaseMessage {

    /**
     * 大小
     */
    private Long file_length;

    /**
     * 名称
     */
    private String filename;

    /**
     * 密钥
     */
    private String secret;

    /**
     * 链接
     */
    private String url;
}
