package com.drstrong.health.im.domain.message;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @description:
 * @author: xushaohua
 * @date: 2021-8-23
 */
@Data
@Accessors(chain = true)
public class UrlTrans implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 待转换的url
     */
    private String msgId;

    /**
     * 待转换的url
     */
    private String url;

    /**
     * secret
     */
    private String secret;
}
