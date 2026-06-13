package com.drstrong.health.assistant.strategy.smsTemplate.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.enums.SmsTemplateEnum;
import com.drstrong.health.assistant.model.request.smsTemplate.PatientFourTemplateReq;
import com.drstrong.health.assistant.strategy.smsTemplate.ISmsTemplateStrategy;
import com.drstrong.health.assistant.util.DesensitizationUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Slf4j
@Component("PatientFourTemplate")
public class PatientFourTemplateImpl implements ISmsTemplateStrategy {

    @Override
    public String getTemplateContent(JSONObject templateParas) {
        // 转化获取短信变量
        String[] datas = getTemplateParas(templateParas);
        return SmsTemplateUtil.replacePlaceholders(SmsTemplateEnum.PATIENT_FOUR.getTemplateContent(), datas);
    }

    @Override
    public String[] getTemplateParas(JSONObject templateParas) {
        PatientFourTemplateReq req = JSONObject.toJavaObject(templateParas, PatientFourTemplateReq.class);
        String[] datas = null;
        String urlMid = StrUtil.isNotEmpty(req.getMid()) ? "?mid=" + req.getMid() : "";
        if (Objects.nonNull(req) && StrUtil.isNotEmpty(req.getDoctorName())) {
            datas = new String[]{req.getDoctorName(), urlMid};
        } else {
            datas = new String[]{"您", urlMid};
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