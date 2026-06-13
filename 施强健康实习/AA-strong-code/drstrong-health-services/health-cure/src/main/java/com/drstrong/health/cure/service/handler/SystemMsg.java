package com.drstrong.health.cure.service.handler;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SystemMsg {

    /**
     * 消息类型描述
     */
    private String msgTypeDesc;
    /**
     * 内容
     */
    private String content;

}
