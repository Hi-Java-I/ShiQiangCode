package com.drstrong.health.eventcenter.mq.consumer.message;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ImMsgAiMqMsg;
import com.drstrong.health.eventcenter.feign.message.MessageFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * MQ消费者——IM消息ai标识
 *
 * @author zhangzhenwu@cnstrong.cn
 * @date 2024/12/24
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "message", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${imMsg.assistant.ai.topic}", consumeMode = ConsumeMode.ORDERLY, consumerGroup = "${imMsg.assistant.ai.group}")
public class ImMsgAiConsumerListener implements RocketMQListener<ImMsgAiMqMsg> {

    @Resource
    private MessageFeignClient messageFeignClient;

    @Override
    public void onMessage(ImMsgAiMqMsg message) {
        log.info("【{}】---【message服务】---【ai处理发送】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        messageFeignClient.handleImMsgAssistantAi(message);
        log.info("【{}】---【ai处理发送】---消费成功", message.getMessageId());
    }

}