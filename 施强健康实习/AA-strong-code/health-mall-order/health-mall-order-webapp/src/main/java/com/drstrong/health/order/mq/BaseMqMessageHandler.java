package com.drstrong.health.order.mq;

import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.mq.support.IMqMessage;
import com.drstrong.health.order.mq.model.event.IMqMessageWithOutSerialNumber;
import com.drstrong.health.ware.mq.model.OrderUpdateSkuStockMqEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.client.producer.SendStatus;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @ClassName: BaseMqMessageHandler
 * @Author:fant
 * @Description: mq处理基类，公共mq处理方法
 * @Date:Create in 11:22 2021/12/21
 * @version: v1.0
 */
@Slf4j
@Service
public class BaseMqMessageHandler {


    public static final String MALL_ORDER_PRODUCER_GROUP_TEST = "gid_health_mall_order_producer_test";
    public static final String MALL_ORDER_PRODUCER_GROUP_PRO = "gid_health_mall_order_producer_pro";

    @Autowired
    @Qualifier("rocketMQTemplate")
    RocketMQTemplate rocketMqTemplate;


    /**
     * 发送普通mq消息
     *
     * @param topic
     * @param tag
     * @param iMqMessage
     */
    public void sendMsg(String topic, String tag, IMqMessage iMqMessage) {
        log.info("sendMsg start ,topic:[{}], tag:[{}], content:[{}]", topic, tag, iMqMessage);
        Message<IMqMessage> message = MessageBuilder.withPayload(iMqMessage).build();
        String destination = "";
        if (StringUtils.isNotEmpty(tag)) {
            destination = String.format("%s:%s", topic, tag);
        } else {
            destination = topic;
        }
        SendResult sendResult = rocketMqTemplate.syncSend(destination, message, 3000);
        if (sendResult.getSendStatus().equals(SendStatus.SEND_OK)) {
            log.info("send message to mq success,topic:[{}], tag:[{}], content:[{}]", topic, tag, iMqMessage);
        } else {
            log.error("send message to mq failed,topic:[{}], tag:[{}], content:[{}], rocketMq sendResult:[{}]", topic, tag, iMqMessage, sendResult);
            throw new BusinessException("发送mq消息失败");
        }
    }


    /**
     * 发送不包含serialNum的普通mq消息
     *
     * @param topic
     * @param tag
     * @param iMqMessageWithOutSerialNumber
     */
    public void sendMsgWithOutSerialNumber(String topic, String tag, IMqMessageWithOutSerialNumber iMqMessageWithOutSerialNumber) {
        log.info("sendMsg start ,topic:[{}], tag:[{}], content:[{}]", topic, tag, iMqMessageWithOutSerialNumber);
        Message<IMqMessageWithOutSerialNumber> message = MessageBuilder.withPayload(iMqMessageWithOutSerialNumber).build();
        String destination = "";
        if (StringUtils.isNotEmpty(tag)) {
            destination = String.format("%s:%s", topic, tag);
        } else {
            destination = topic;
        }
        SendResult sendResult = rocketMqTemplate.syncSend(destination, message, 3000);
        if (sendResult.getSendStatus().equals(SendStatus.SEND_OK)) {
            log.info("send message to mq success,topic:[{}], tag:[{}], content:[{}]", topic, tag, iMqMessageWithOutSerialNumber);
        } else {
            log.error("send message to mq failed,topic:[{}], tag:[{}], content:[{}], rocketMq sendResult:[{}]", topic, tag, iMqMessageWithOutSerialNumber, sendResult);
            throw new BusinessException("发送mq消息失败");
        }
    }

    /**
     * 发送顺序消息
     * @param topic
     * @param orderUpdateSkuStockMqEvent
     * @param hashKey
     */
    public void sendHashMessage(String topic, OrderUpdateSkuStockMqEvent orderUpdateSkuStockMqEvent, String hashKey) {
        log.info("sendMsg start ,topic:[{}], content:[{}]", topic, orderUpdateSkuStockMqEvent);
        Message<OrderUpdateSkuStockMqEvent> message = MessageBuilder.withPayload(orderUpdateSkuStockMqEvent).build();
        SendResult sendResult = rocketMqTemplate.syncSendOrderly(topic, message, hashKey, 3000);
        if (sendResult.getSendStatus().equals(SendStatus.SEND_OK)) {
            log.info("send message to mq success,topic:[{}], content:[{}]", topic, orderUpdateSkuStockMqEvent);
        } else {
            log.error("send message to mq failed,topic:[{}], hashkey:[{}], content:[{}], rocketMq sendResult:[{}]", topic, hashKey, orderUpdateSkuStockMqEvent, sendResult);
            throw new BusinessException("发送mq消息失败");
        }
    }





    /**
     * 发送延时消息
     * RocketMQ不支持任意时间的延时，默认支持以下几个固定的延时等级，如1m就用5表示，10s用3表示
     * 1s 5s 10s 30s 1m 2m 3m 4m 5m 6m 7m 8m 9m 10m 20m 30m 1h 2h
     * {@link com.drstrong.health.common.enums.MqDelayLevelEnum}
     *
     * @param topic
     * @param tag
     * @param delayLevel
     * @param iMqMessage
     */
    public void sendDelayMsg(String topic, String tag, int delayLevel, IMqMessage iMqMessage) {
        Message<IMqMessage> message = MessageBuilder.withPayload(iMqMessage).build();
        String destination = "";
        if (StringUtils.isNotEmpty(tag)) {
            destination = String.format("%s:%s", topic, tag);
        } else {
            destination = topic;
        }
        SendResult sendResult = rocketMqTemplate.syncSend(destination, message, 3000, delayLevel);
        if (sendResult.getSendStatus().equals(SendStatus.SEND_OK)) {
            log.info("send delay message to mq success,topic:[{}], tag:[{}], delayLevel:[{}], content:[{}]", topic, tag, delayLevel, iMqMessage);
        } else {
            log.error("send delay message to mq failed,topic:[{}], tag:[{}], delayLevel:[{}], content:[{}], rocketMq sendResult:[{}]", topic, tag, delayLevel, iMqMessage, sendResult);
            throw new BusinessException("发送mq消息失败");
        }
    }

}
