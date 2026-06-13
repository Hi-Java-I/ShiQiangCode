package com.drstrong.health.assistant.strategy.smsTemplate;

import com.alibaba.fastjson.JSONObject;

/**
 * @Author: zsy
 * @Date: 2024/10/14 9:29
 */
public interface ISmsTemplateStrategy {

    /**
     * 填充短信模板内容
     *
     * @param templateParas
     * @return
     */
    String getTemplateContent(JSONObject templateParas);

    /**
     * 获取短信变量
     *
     * @param templateParas
     * @return
     */
    String[] getTemplateParas(JSONObject templateParas);


    String desensitizationSmsInfo(String smsInfo);
}
