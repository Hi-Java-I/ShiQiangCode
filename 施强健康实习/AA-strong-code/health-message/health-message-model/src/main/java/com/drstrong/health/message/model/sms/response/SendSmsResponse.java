package com.drstrong.health.message.model.sms.response;

import lombok.Data;

/**
 * @Author: zsy
 * @Date: 2024/10/24 15:15
 */
@Data
public class SendSmsResponse {
    /**
     * 短信状态码
     */
    private String statusCode;
    /**
     * 提示信息
     */
    private String statusMsg;
    /**
     * 短信唯一码
     */
    private String smsMsgId;
}
