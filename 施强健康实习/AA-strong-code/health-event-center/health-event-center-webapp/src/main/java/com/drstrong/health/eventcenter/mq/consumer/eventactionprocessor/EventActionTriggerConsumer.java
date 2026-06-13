package com.drstrong.health.eventcenter.mq.consumer.eventactionprocessor;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.eventcenter.feign.eventactionprocessor.EventActionTriggerRemoteApi;
import com.drstrong.health.model.request.trigger.TriggerParamRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2025/2/13 19:56
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "eventaction", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${rocketmq.event.action.trigger.topic:topId_event_action_trigger}", selectorExpression = "${rocketmq.event.action.trigger.topic:tagId_event_action_trigger}", consumeMode = ConsumeMode.ORDERLY, consumerGroup = "${rocketmq.event.action.trigger.consumer:gId_event_action_trigger}")
public class EventActionTriggerConsumer implements RocketMQListener<TriggerParamRequest> {

    @Resource
    private EventActionTriggerRemoteApi eventActionTriggerRemoteApi;

    @Override
    public void onMessage(TriggerParamRequest triggerParamRequest) {
        log.info("【eventaction服务】---【触发动作】--- 请求体：{}", JSON.toJSONString(triggerParamRequest));
        Result<Void> trigger = eventActionTriggerRemoteApi.trigger(triggerParamRequest);
        log.info("【eventaction服务】---【触发动作】消费成功,result：{}", JSON.toJSONString(trigger));
    }
}
