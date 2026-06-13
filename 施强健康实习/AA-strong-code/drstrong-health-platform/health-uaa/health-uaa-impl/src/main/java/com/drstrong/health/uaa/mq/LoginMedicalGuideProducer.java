package com.drstrong.health.uaa.mq;

import com.drstrong.health.common.mq.LoginMedicalGuideMqMsg;
import com.drstrong.health.uaa.mq.handler.MqMessageHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class LoginMedicalGuideProducer {
    @Resource
    private MqMessageHandler mqMessageHandler;

    @Value("${health.uaa.rocketmq.topic.uaa-medical-guide-topic}")
    private String loginMedicalGuideTopic;

    @Value("${health.uaa.rocketmq.topic.uaa-medical-guide-seconds:3}")
    private Long loginMedicalGuideSeconds;

//    @Value("${health.uaa.rocketmq.tag.uaa-medical-guide-tag}")
//    private String loginMedicalGuideTag;

    public void send(LoginMedicalGuideMqMsg msg) {
        try {
            log.info("用户登录发送导诊消息 msg：{} loginMedicalGuideSeconds:{}", msg, loginMedicalGuideSeconds);
            mqMessageHandler.sendSelfDefineDelayMsg(loginMedicalGuideTopic, null, loginMedicalGuideSeconds, msg);
        } catch (Exception e) {
            log.error("Topic-{} 发送用户登录导诊通知异常", loginMedicalGuideTopic, e);
        }
    }
}
