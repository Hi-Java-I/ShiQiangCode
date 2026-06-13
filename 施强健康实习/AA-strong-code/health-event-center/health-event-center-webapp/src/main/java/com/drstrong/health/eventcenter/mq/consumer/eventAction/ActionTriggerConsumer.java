package com.drstrong.health.eventcenter.mq.consumer.eventAction;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.EventActionTriggerMqMsg;
import com.drstrong.health.eventactionprocessor.remote.api.EventActionMqRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 行为触发消费者
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 14:33 2025/2/6
 * @description ：行为触发消费者
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "eventAction", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${eventAction.trigger.topic}", consumeMode = ConsumeMode.ORDERLY, consumerGroup = "${eventAction.trigger.group}")
public class ActionTriggerConsumer implements RocketMQListener<EventActionTriggerMqMsg> {

    @Resource
    private EventActionMqRemoteApi eventActionMqRemoteApi;

    @Override
    public void onMessage(EventActionTriggerMqMsg eventActionTriggerMqMsg) {
        log.info("【eventAction服务】---【事件行为触发】--- 请求体：{}", JSON.toJSONString(eventActionTriggerMqMsg));
        eventActionMqRemoteApi.triggerEventAction(eventActionTriggerMqMsg);
        log.info("【eventAction服务】---【事件行为触发】消费成功,请求体：{}", JSON.toJSONString(eventActionTriggerMqMsg));
    }
}
