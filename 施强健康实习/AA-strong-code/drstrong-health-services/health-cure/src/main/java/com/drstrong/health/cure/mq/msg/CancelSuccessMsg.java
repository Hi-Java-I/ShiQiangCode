package com.drstrong.health.cure.mq.msg;

import com.drstrong.health.common.im.System50Msg;
import lombok.Data;

/**
 * @Author andy
 * @CDate 2025/1/16
 */
@Data
public class CancelSuccessMsg extends System50Msg {

    private String content;

}