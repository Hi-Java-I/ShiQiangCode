package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 系统消息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemMessage implements ImMessage {
    /**
     * 内容
     */
    private String content;

    /**
     * 业务类型描述(可以为空)，例：订单通知
     * 免费问诊开始，用这个字段是否为service_pack区分是否使用了服务包
     */
    private String msgTypeDesc;
}
