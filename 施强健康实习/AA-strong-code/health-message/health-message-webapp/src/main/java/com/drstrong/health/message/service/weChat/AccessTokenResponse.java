package com.drstrong.health.message.service.weChat;

import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/1 17:25
 */
@Data
public class AccessTokenResponse implements Serializable {
    private static final long serialVersionUID = -4808318366891297685L;

    private String access_token;

    private Integer expires_in;
}
