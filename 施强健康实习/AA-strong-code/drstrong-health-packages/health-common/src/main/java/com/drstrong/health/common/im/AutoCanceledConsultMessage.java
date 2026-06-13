package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 超时自动取消息 24100
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AutoCanceledConsultMessage implements ImMessage {

    /**
     * 自动取消的问诊id
     */
    private String consultId;

}
