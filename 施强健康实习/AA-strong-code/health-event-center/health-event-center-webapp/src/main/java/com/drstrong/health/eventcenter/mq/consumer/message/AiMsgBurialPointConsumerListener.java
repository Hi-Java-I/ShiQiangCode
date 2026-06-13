package com.drstrong.health.eventcenter.mq.consumer.message;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.MessageAIChatRecordEventMqMsg;
import com.drstrong.health.eventcenter.feign.message.MessageFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * MQ消费者——AI消息埋点
 *
 * @author zhangzhenwu@cnstrong.cn
 * @date 2024/12/26
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "message", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${ai.msg.burial.point.topic}", consumeMode = ConsumeMode.ORDERLY, consumerGroup = "${ai.msg.burial.point.group}")
public class AiMsgBurialPointConsumerListener implements RocketMQListener<MessageAIChatRecordEventMqMsg> {

    @Resource
    private MessageFeignClient messageFeignClient;

    @Override
    public void onMessage(MessageAIChatRecordEventMqMsg message) {
        log.info("【{}】---【message服务】---【AI消息埋点】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        messageFeignClient.aiMsgBurialPoint(message);
        log.info("【{}】---【AI消息埋点】---消费成功", message.getMessageId());
    }

}