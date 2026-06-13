package com.drstrong.health.third.party.sms.service.impl;

import com.drstrong.health.assistant.model.request.SmsInfoCallBackRequest;
import com.drstrong.health.third.party.sms.plus.HuaweiSmsRemotePlusService;
import com.drstrong.health.third.party.sms.service.IHuaweiSmsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 华为云短信服务实现
 *
 * @Author ：leonis wu
 * @Date ： Created in 15:48 2024/10/11
 * @Description：华为云短信服务实现
 * @Modified By：
 */
@Service
@Slf4j
public class HuaweiSmsServiceImpl implements IHuaweiSmsService {

    @Resource
    private HuaweiSmsRemotePlusService huaweiSmsRemotePlusService;

    @Override
    public void smsCallback(SmsInfoCallBackRequest request) {
        log.info("接收到华为云短信回调，参数:{}", request);
        huaweiSmsRemotePlusService.smsCallback(request);
        log.info("处理华为云短信回调结束");

    }
}
