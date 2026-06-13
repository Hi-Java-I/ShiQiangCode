package com.drstrong.health.uaa.mq;

import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.uaa.UserMessage;
import com.drstrong.health.common.uaa.mq.UaaMqConstants;
import com.drstrong.health.uaa.mq.support.MqMsg;
import com.drstrong.health.uaa.mq.support.RocketMqSupport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class LoginNotificationProducer {
    @Resource
    private RocketMqSupport producer;

    @Value("${health.uaa.rocketmq.topic.uaa-notification-topic}")
    private String uaaNotificationTopic;

    public Result<Void> send(UserMessage userMessage) {
        try {
//            producer.asyncSend(new MqMsg<>(UaaMqConstants.UAA_NOTIFICATION_TOPIC, UaaMqConstants.UAA_NOTIFICATION_LOGIN_TAG, userMessage), new SimpleSendCallback(UaaMqConstants.UAA_NOTIFICATION_TOPIC));
            producer.asyncSend(new MqMsg<>(uaaNotificationTopic, UaaMqConstants.UAA_NOTIFICATION_LOGIN_TAG, userMessage), new SimpleSendCallback(UaaMqConstants.UAA_NOTIFICATION_TOPIC));
        } catch (Exception e) {
//            log.error("Topic-{} 发送用户登录通知", UaaMqConstants.UAA_NOTIFICATION_TOPIC, e);
            log.error("Topic-{} 发送用户登录通知", uaaNotificationTopic, e);
            return Result.failed(ResultStatus.FAIL);
        }

        return Result.success();
    }
}
