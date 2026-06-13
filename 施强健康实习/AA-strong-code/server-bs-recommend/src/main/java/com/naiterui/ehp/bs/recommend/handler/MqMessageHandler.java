package com.naiterui.ehp.bs.recommend.handler;


import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.mq.support.IMqMessage;
import com.drstrong.health.rocket.delay.producer.DelayMqProducer;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.client.producer.SendStatus;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;


@Slf4j
@Service
public class MqMessageHandler {
    @Autowired
    RocketMQTemplate rocketMQTemplate;

    @Resource
    private DelayMqProducer delayMqProducer;

    /**
     * 发送延时消息
     * RocketMQ不支持任意时间的延时，默认支持以下几个固定的延时等级，如1m就用5表示，10s用3表示
     * 1s 5s 10s 30s 1m 2m 3m 4m 5m 6m 7m 8m 9m 10m 20m 30m 1h 2h
     *
     * @param topic
     * @param tag
     * @param delayLevel
     * @param iMqMessage
     */
    public void sendDelyMsg(String topic, String tag, int delayLevel, IMqMessage iMqMessage) {
        Message<IMqMessage> message = MessageBuilder.withPayload(iMqMessage).build();
        String destination = "";
        if (StringUtils.isNotEmpty(tag)) {
            destination = String.format("%s:%s", topic, tag);
        } else {
//            destination = topic;
            destination = String.format("%s:%s", topic, "*");
        }
        SendResult sendResult = rocketMQTemplate.syncSend(destination, message, 3000, delayLevel);
        if (sendResult.getSendStatus().equals(SendStatus.SEND_OK)) {
            log.info("send delay message to mq success,topic:[{}], tag:[{}], delayLevel:[{}], content:[{}]", topic, tag, delayLevel, iMqMessage);
        } else {
            log.info("send delay message to mq failed,topic:[{}], tag:[{}], delayLevel:[{}], content:[{}], rocketMq sendResult:[{}]", topic, tag, delayLevel, iMqMessage, sendResult);
            throw new BusinessException(String.format("send delay message to mq failed,topic:[{%s}] rocketMq sendResult:[{}]",topic,sendResult));
        }
    }


    /**
     * 发送即时mq消息
     *
     * @param topic
     * @param tag
     * @param iMqMessage
     */
    public void sendMsg(String topic, String tag, IMqMessage iMqMessage) {
        Message<IMqMessage> message = MessageBuilder.withPayload(iMqMessage).build();
        String destination = "";
        if (StringUtils.isNotEmpty(tag)) {
            destination = String.format("%s:%s", topic, tag);
        } else {
            destination = topic;
        }
        SendResult sendResult = rocketMQTemplate.syncSend(destination, message,3000);
        if (sendResult.getSendStatus().equals(SendStatus.SEND_OK)) {
            log.info("send message to mq success,topic:[{}], tag:[{}], content:[{}],sendResult:[{}]", topic, tag, iMqMessage, sendResult);
        } else {
            log.error("send message to mq failed,topic:[{}], tag:[{}], content:[{}], rocketMq sendResult:[{}]", topic, tag, iMqMessage, sendResult);
        }
    }

    /**
     * 发送自定义延时消息
     *
     * @param topic topic名称
     * @param tag tag名称
     * @param delaySeconds 延时秒数
     * @param iMqMessage 消息内容
     */
    public void sendSelfDefineDelayMsg(String topic, String tag, long delaySeconds, IMqMessage iMqMessage) {
        if (StringUtils.isEmpty(topic)) {
            throw new IllegalArgumentException("topic can not be null");
        }
        SendResult sendResult = delayMqProducer.sendDelay(topic, tag, iMqMessage, delaySeconds);
        if (sendResult.getSendStatus().equals(SendStatus.SEND_OK)) {
            log.info("sendSelfDefineDelayMsg success,topic:[{}], tag:[{}], delaySeconds:[{}], content:[{}]", topic, tag, delaySeconds, iMqMessage);
        } else {
            log.error("sendSelfDefineDelayMsg failed,topic:[{}], tag:[{}], delaySeconds:[{}], content:[{}], rocketMq sendResult:[{}]", topic, tag, delaySeconds, iMqMessage, sendResult);
        }
    }
    /**
     * 发送mq顺序消息
     *
     * @param topic
     * @param tag
     * @param iMqMessage
     */
    public void sendOrderMsg(String topic, String tag, IMqMessage iMqMessage) {
        Message<IMqMessage> message = MessageBuilder.withPayload(iMqMessage).build();
        String destination = "";
        if (StringUtils.isNotEmpty(tag)) {
            destination = String.format("%s:%s", topic, tag);
        } else {
            destination = topic;
        }
        SendResult sendResult = rocketMQTemplate.syncSendOrderly(destination, message, "recom-sign-retry");
        if (sendResult.getSendStatus().equals(SendStatus.SEND_OK)) {
            log.info("send message to mq success,topic:[{}], tag:[{}], content:[{}]", topic, tag, iMqMessage);
        } else {
            log.error("send message to mq failed,topic:[{}], tag:[{}], content:[{}], rocketMq sendResult:[{}]", topic, tag, iMqMessage, sendResult);
        }
    }
}
