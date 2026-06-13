package com.drstrong.health.user.mq;

import com.drstrong.health.common.uaa.UserMessage;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/2/13 16:11
 */

@Component
@Slf4j
public class RegisterProducer {
    @Value("${user.register.notification.topic:topId_user_register_notification_topic}")
    private String userRegisterTopic;

    @Resource
    private RocketMQTemplate rocketMQTemplate;

    public void sendBaseSalesRequest(UserMessage userMessage) {
        log.info("用户注册发送Mq通知，param:{}", userMessage);
        rocketMQTemplate.convertAndSend(userRegisterTopic, userMessage);
    }
}
