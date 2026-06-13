package com.drstrong.health.eventcenter.mq.consumer.message;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.eventcenter.feign.message.MessageFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * MQ消费者——全病程告警
 *
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "message", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${message.system.alarm.topic}", selectorExpression = "${message.whole.process.alarm.tag:tagId_message_whole_process_alarm}", consumeMode = ConsumeMode.ORDERLY, consumerGroup = "${message.whole.process.alarm.group:gId_message_whole_process_alarm}")
public class WholeProcessConsumerListener implements RocketMQListener<BaseMessage> {

    @Autowired
    private MessageFeignClient messageFeignClient;

    @Override
    public void onMessage(BaseMessage baseMessage) {
        log.info("【{}】---【message服务】---【全病程告警】---请求体：{}", baseMessage.getMessageId(), JSON.toJSONString(baseMessage));
        messageFeignClient.wholeProcessAlarm(baseMessage);
        log.info("【{}】---【全病程告警】---消费成功", baseMessage.getMessageId());
    }
}
