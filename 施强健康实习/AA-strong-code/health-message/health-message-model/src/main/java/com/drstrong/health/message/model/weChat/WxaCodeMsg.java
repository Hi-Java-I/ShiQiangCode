package com.drstrong.health.message.model.weChat;

import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/5/29
 */
@Data
public class WxaCodeMsg {

    private String scene;

    private String page;

    private String env_version;
}
