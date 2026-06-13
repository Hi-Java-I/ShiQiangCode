package com.drstrong.health.producer.mq;

import com.drstrong.health.common.mq.support.IMqMessage;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.client.producer.SendStatus;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class MqMessageHandler {

    @Autowired
    RocketMQTemplate rocketMQTemplate;

    /**
     * 发送消息
     */
    public void sendMsg(String topic, String tag, IMqMessage iMqMessage) {
        log.info("start send synchronous message to mq ,topic:[{}], tag:[{}],content:[{}]", topic, tag, iMqMessage);
        Message<IMqMessage> message = MessageBuilder.withPayload(iMqMessage).build();
        String destination = "";
        if (StringUtils.isNotEmpty(tag)) {
            destination = String.format("%s:%s", topic, tag);
        } else {
            destination = topic;
        }
        SendResult sendResult = rocketMQTemplate.syncSend(destination, message, 3000);
        if (sendResult.getSendStatus().equals(SendStatus.SEND_OK)) {
            log.info("send synchronous message to mq success,topic:[{}], tag:[{}],content:[{}]", topic, tag, iMqMessage);
        } else {
            log.error("send synchronous message to mq failed,topic:[{}], tag:[{}], content:[{}], rocketMq sendResult:[{}]", topic, tag, iMqMessage, sendResult);
        }
    }
}
