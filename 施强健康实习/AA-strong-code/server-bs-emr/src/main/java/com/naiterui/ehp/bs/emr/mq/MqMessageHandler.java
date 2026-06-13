package com.naiterui.ehp.bs.emr.mq;


import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.mq.support.IMqMessage;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.client.producer.SendStatus;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;


@Slf4j
@Service
public class MqMessageHandler {
    @Autowired
    RocketMQTemplate rocketMQTemplate;

    // @ 张志煋
    // 预发布环境rocketmq修改约定：
    // 1、配置文件修改topic = 生产环境topic + _pre后缀
    // 2、检查各服务的RocketMQTemplate的方法，在其前面嵌入如下代码
    @Autowired
    private Environment environment;

    /**
     * 发送延时消息
     * RocketMQ不支持任意时间的延时，默认支持以下几个固定的延时等级，如1m就用5表示，10s用3表示
     * 1s 5s 10s 30s 1m 2m 3m 4m 5m 6m 7m 8m 9m 10m 20m 30m 1h 2h
     *
     * @param topic
     * @param tag
     * @param delayLevel
     * @param iMqMessage*/

    public void sendDelyMsg(String topic, String tag, int delayLevel, IMqMessage iMqMessage) {

        // 获取当前环境
        String env = environment.getActiveProfiles()[0];
        if ("pre".equals(env)) {
            if (topic.endsWith("_pre") || topic.endsWith("Pre")) {

            } else if (topic.contains("_")) {
                topic = topic + "_pre";
            } else {
                topic = topic + "Pre";
            }
        }

        Message<IMqMessage> message = MessageBuilder.withPayload(iMqMessage).build();
        String destination = "";
        if (StringUtils.isNotEmpty(tag)) {
            destination = String.format("%s:%s", topic, tag);
        } else {
            destination = topic;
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
            log.info("send message to mq success,topic:[{}], tag:[{}], content:[{}]", topic, tag, iMqMessage);
        } else {
            log.error("send message to mq failed,topic:[{}], tag:[{}], content:[{}], rocketMq sendResult:[{}]", topic, tag, iMqMessage, sendResult);
        }
    }
}
