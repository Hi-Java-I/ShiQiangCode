package com.drstrong.health.message.model.sms.request;

import lombok.Data;

/**
 * @Author: zsy
 * @Date: 2024/10/24 14:12
 */
@Data
public class SendSmsRequest {
    /**
     * 接收人电话
     */
    private String phone;
    /**
     * 模板id
     */
    private Integer templateId;
    /**
     * 短信模板变量
     */
    private String[] datas;
    /**
     * 扩展信息
     */
    private String extend;
}
