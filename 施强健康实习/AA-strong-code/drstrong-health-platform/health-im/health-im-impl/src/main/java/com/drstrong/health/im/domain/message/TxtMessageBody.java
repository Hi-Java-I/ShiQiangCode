package com.drstrong.health.im.domain.message;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class TxtMessageBody extends MessageBody {
    /**
     * 消息体
     */
    private String msg;
}
