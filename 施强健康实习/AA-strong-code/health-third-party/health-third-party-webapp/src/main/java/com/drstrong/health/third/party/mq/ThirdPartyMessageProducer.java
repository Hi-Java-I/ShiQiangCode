package com.drstrong.health.third.party.mq;

import com.drstrong.health.common.mq.GenericMessageMsg;
import com.drstrong.health.third.party.mq.handler.MqMessageHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @Author Zan
 * @Create 2025/4/17 15:29
 * @ClassName: ThirdPartyMessageProducer
 * @Description : 三方消息MQ生产者
 */
@Component
@Slf4j
public class ThirdPartyMessageProducer {

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Value("${rocketmq.generic.message.topic}")
    private String genericThirdPartyMessageTopic;

    @Value("${rocketmq.generic.message.tag}")
    private String genericThirdPartyMessageTag;

    public void sendGenericMessage(GenericMessageMsg genericMessageMsg) {
        log.info("通用方法——发送MQ处理医生系统消息入参, genericMessageMsg:{}",  genericMessageMsg);
        mqMessageHandler.sendMsg(genericThirdPartyMessageTopic, genericThirdPartyMessageTag, genericMessageMsg);
    }
}
