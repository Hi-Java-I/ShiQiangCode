package com.drstrong.health.user.utils;

import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.drstrong.health.common.utils.JacksonMapper;
import com.drstrong.health.common.utils.MobileUtil;
import com.drstrong.health.user.properties.sms.SmsProperties;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.*;

@Slf4j
@Component
public class SmsUtil {
    private SmsUtil() {

    }
    @Autowired
    private SmsProperties smsProperties;

    public void sendSms(String phone, String templateId, String msg) {
        sendSms(phone, templateId, Collections.singletonList(msg).toArray());
    }

    /**
     * 单条短信发送
     */
    public void sendSms(String phone, String templateId, Object[] datas) {
        if (!MobileUtil.isMobileNum(phone)) {
            log.warn("[发送短信]--非法的手机号电话号码:{} 模板ID:{} 参数：{}", phone, templateId, datas);
            return;
        }
        try {
            Map<String, Object> paramsMap = new HashMap<>();
            paramsMap.put("appId", smsProperties.getAppId());
            paramsMap.put("phone", phone);
            paramsMap.put("templateId", templateId);
            if (datas != null) {
                paramsMap.put("datas", datas);
            }
            log.info("调用发送短信接口：url: {}, params: {}", smsProperties.getUrl(), JacksonMapper.toJson(paramsMap));
            HttpResponse execute = HttpUtil.createPost(smsProperties.getUrl()).form(paramsMap).execute();

            if (execute.getStatus() != HttpStatus.OK.value()) {
                int status = execute.getStatus();
                log.error("[HttpErr]调用发送短信接口网络错误status: {},电话号码:{} 模板ID:{} 参数：{}", status, phone, templateId, datas);
                return;
            }

            String json = execute.body();
            if (StringUtils.isEmpty(json)) {
                log.warn("调用发送短信接口返回结果为空,电话号码:{} 模板ID:{} 参数：{}", phone, templateId, datas);
                return;
            }

            JsonNode node = JacksonMapper.toNode(json);
            int code = node.get("code").intValue();
            if (code != 0) {
                log.warn("调用发送短信接口返回失败:电话号码:{} 模板ID:{} 参数：{},result: {}", phone, templateId, datas, json);
            }
        } catch (Exception e) {
            log.error("[发送短信]--发送短信失败,电话号码:{} 模板ID:{} 参数：{}", phone, templateId, datas, e);
        }

    }


    public String generateSmsCode() {
        return generateCode(smsProperties.getLength(), smsProperties.getBaseCode());
    }

    public String generateCode(int length, String code) {
        Random random = new Random(System.currentTimeMillis());
        StringBuilder randomCode = new StringBuilder();
        for (int i = 0; i < length; i++) {
            int start = random.nextInt(code.length());
            String strRand = code.substring(start, start + 1);
            randomCode.append(strRand);
        }
        return randomCode.toString();
    }
}