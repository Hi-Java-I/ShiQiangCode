package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.MsgReadNotifyDelayMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author huangpeng
 * @description IM消息已读的通知
 * @since 2024/7/11
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "im", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${im.msg.read.delay.notify.topic}", consumerGroup = "${im.msg.read.delay.notify.group}")
public class MsgReadNotifyDelayConsumer implements RocketMQListener<MsgReadNotifyDelayMqMsg> {

    @Resource
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(MsgReadNotifyDelayMqMsg msgReadNotifyDelayMqMsg) {
        try {
            log.info("【{}】---【消息已读的延迟通知】---请求体：{}", msgReadNotifyDelayMqMsg.getMessageId(), JSON.toJSONString(msgReadNotifyDelayMqMsg));
            doctorAssistantFeignClient.completeUnderConsultationWaitForReplyBacklog(msgReadNotifyDelayMqMsg);
            log.info("【{}】---【消息已读的延迟通知】---消费成功", msgReadNotifyDelayMqMsg.getMessageId());
        } catch (Exception e) {
            log.error("invoke recommendFeignClient sinforMsgReadNotifyMqMsg error", e);
        }
    }
}
