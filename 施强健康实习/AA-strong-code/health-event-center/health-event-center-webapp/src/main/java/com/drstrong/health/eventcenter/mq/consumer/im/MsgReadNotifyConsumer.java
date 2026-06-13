package com.drstrong.health.eventcenter.mq.consumer.im;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.MsgReadNotifyMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import com.drstrong.health.eventcenter.feign.recommend.RecommendFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author huangpeng
 * @description IM消息已读的广播通知(后续接入的业务新建Consumer消费即可)
 * @since 2024/7/11
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "im", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${im.msg.read.notify.topic}", consumerGroup = "${im.msg.read.notify.group}")
public class MsgReadNotifyConsumer implements RocketMQListener<MsgReadNotifyMqMsg> {

    @Resource
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Resource
    private RecommendFeignClient recommendFeignClient;

    @Override
    public void onMessage(MsgReadNotifyMqMsg msgReadNotifyMqMsg) {
        try {
            log.info("【{}】---【消息已读通知】---请求体：{}", msgReadNotifyMqMsg.getMessageId(), JSON.toJSONString(msgReadNotifyMqMsg));
            recommendFeignClient.sinforMsgReadNotifyMqMsg(msgReadNotifyMqMsg);
            doctorAssistantFeignClient.close(msgReadNotifyMqMsg);
            log.info("【{}】---【消息已读通知】---消费成功", msgReadNotifyMqMsg.getMessageId());
        } catch (Exception e) {
            log.error("invoke recommendFeignClient sinforMsgReadNotifyMqMsg error", e);
        }
    }
}
