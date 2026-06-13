package com.drstrong.health.assistant.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author: zsy
 * @Date: 2024/10/22 16:20
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SmsResultVO {

    /**
     * 状态码 0 成功 1失败
     */
    private Integer code;

    /**
     * 短信ID
     */
    private String smsMsgId;

    /**
     * 提示信息
     */
    private String message;

    public SmsResultVO(Integer code) {
        this.code = code;
    }

    public SmsResultVO(Integer code, String message) {
        this.message = message;
        this.code = code;
    }
}
