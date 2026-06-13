package com.drstrong.health.message.service.sms.Impl;

import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.message.constants.SmsConstant;
import com.drstrong.health.message.model.sms.request.SendSmsRequest;
import com.drstrong.health.message.model.sms.response.SendSmsResponse;
import com.drstrong.health.message.properties.SmsDelayProperties;
import com.drstrong.health.message.service.handle.SmsHandler;
import com.drstrong.health.message.service.sms.ISmsService;
import com.drstrong.health.redis.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Service
public class SmsServiceImpl implements ISmsService {

    @Resource
    private SmsDelayProperties smsDelayProperties;

    @Autowired
    private SmsHandler smsHandler;

    @Autowired
    private RedisUtils redisUtils;

    @Override
    public boolean enabled() {
        return smsDelayProperties.getEnabled();
    }


    @Override
    public void send(String content) {
        List<String> template = StrUtil.split(smsDelayProperties.getUndisturbedTemplate(), StrUtil.C_COMMA);
        String templateId = content.split(StrUtil.COLON)[1];
        //是否免打扰短信.是否开启免打扰
        if (enabled() && template.contains(templateId)) {
            //延迟发送
            smsHandler.delaySMSDelivery(content);
        } else {
            //实时发送
            smsHandler.realTimeSMSSending(content);
        }
    }

    @Override
    public Result<SendSmsResponse> sendSms(SendSmsRequest sendSmsRequest) {
        return smsHandler.syncSmsSend(sendSmsRequest);
    }

    @Override
    public String getShortLinkParameters(String shortUrl) {
        Ensure.that(shortUrl).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Object value = redisUtils.get(SmsConstant.SMS_SHORT_URL_BD + shortUrl);
        return value != null ? value.toString() : "";
    }
}


