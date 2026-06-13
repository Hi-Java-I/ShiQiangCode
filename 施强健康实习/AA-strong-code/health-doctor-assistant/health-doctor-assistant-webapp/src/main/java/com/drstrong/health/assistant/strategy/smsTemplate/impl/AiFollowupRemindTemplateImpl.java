package com.drstrong.health.assistant.strategy.smsTemplate.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.enums.SmsTemplateEnum;
import com.drstrong.health.assistant.strategy.smsTemplate.ISmsTemplateStrategy;
import com.drstrong.health.assistant.util.DesensitizationUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

/**
 * 患者短信参数取值规则
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 11:00 2025/3/19
 * @description ：患者短信参数取值规则
 */
@Slf4j
@Component("AiFollowupRemindTemplate")
public class AiFollowupRemindTemplateImpl implements ISmsTemplateStrategy {
    @Override
    public String getTemplateContent(JSONObject templateParas) {
        String[] datas = getTemplateParas(templateParas);
        return SmsTemplateUtil.replacePlaceholders(SmsTemplateEnum.AI_FOLLOWUP_REMIND.getTemplateContent(), datas);
    }

    @Override
    public String[] getTemplateParas(JSONObject templateParas) {
        String hospitalName = templateParas.getString("hospitalName");
        String doctorName = templateParas.getString("doctorName");
        String dateStr = templateParas.getString("dateStr");
        String mid = templateParas.getString("mid");
        String urlMid = StrUtil.isNotEmpty(mid) ? "&mid=" + mid : "";
        String jumpUrl = templateParas.getString("jumpUrl")+urlMid;

        return new String[]{hospitalName, doctorName, dateStr, jumpUrl};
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
