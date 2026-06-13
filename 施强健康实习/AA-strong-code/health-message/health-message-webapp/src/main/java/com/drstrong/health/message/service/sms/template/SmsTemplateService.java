package com.drstrong.health.message.service.sms.template;


/**
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/6/10
 */
public interface SmsTemplateService {

    /**
     * 模板参数处理
     */
    String[] templateParameterHandling(String[] data);
}
