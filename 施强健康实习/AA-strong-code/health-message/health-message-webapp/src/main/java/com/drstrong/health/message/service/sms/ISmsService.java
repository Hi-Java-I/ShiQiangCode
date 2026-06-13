package com.drstrong.health.message.service.sms;


import com.drstrong.health.common.model.Result;
import com.drstrong.health.message.model.sms.request.SendSmsRequest;
import com.drstrong.health.message.model.sms.response.SendSmsResponse;

/**
 * 短信发送服务类
 *
 * @author gujiadi@cnstrong.cn
 * @since 2021/12/24
 */
public interface ISmsService {

    /**
     * 是否启用
     *
     * @return true/false
     */
    boolean enabled();

    /**
     * 短信发送
     * @param content
     */
    void send(String content);

    /**
     * 短信发送
     * @param sendSmsRequest
     */
    Result<SendSmsResponse> sendSms(SendSmsRequest sendSmsRequest);

    /**
     * 获取短链接参数
     * @param shortUrl
     * @return
     */
    String getShortLinkParameters(String shortUrl);
}
