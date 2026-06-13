package com.drstrong.health.assistant.strategy.smsTemplate.impl;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.enums.SmsTemplateEnum;
import com.drstrong.health.assistant.model.request.smsTemplate.PatientTwoTemplateReq;
import com.drstrong.health.assistant.strategy.smsTemplate.ISmsTemplateStrategy;
import com.drstrong.health.assistant.util.DesensitizationUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

/**
 * @Author: zsy
 * @Date: 2024/10/24 17:39
 */
@Slf4j
@Component("DoctorTwoTemplate")
public class DoctorTwoTemplateImpl implements ISmsTemplateStrategy {

    @Override
    public String getTemplateContent(JSONObject templateParas) {
        // 转化获取短信变量
        String[] datas = getTemplateParas(templateParas);
        return SmsTemplateUtil.replacePlaceholders(SmsTemplateEnum.DOCTOR_TWO.getTemplateContent(), datas);
    }

    @Override
    public String[] getTemplateParas(JSONObject templateParas) {
        PatientTwoTemplateReq req = JSONObject.toJavaObject(templateParas, PatientTwoTemplateReq.class);
        String[] datas = null;
        if (req != null && StringUtils.isNotEmpty(req.getMid())) {
            String urlMid = "/" + req.getMid();
            datas = new String[]{urlMid};
        } else {
            datas = new String[]{""};
        }
        return datas;
    }

    @Override
    public String desensitizationSmsInfo(String smsInfo) {
        //链接过敏 防止健管自己点击链接触达
        if (StringUtils.isBlank(smsInfo)) {
            return smsInfo;
        }
        return DesensitizationUtils.desensitizeURL(smsInfo);
    }
}