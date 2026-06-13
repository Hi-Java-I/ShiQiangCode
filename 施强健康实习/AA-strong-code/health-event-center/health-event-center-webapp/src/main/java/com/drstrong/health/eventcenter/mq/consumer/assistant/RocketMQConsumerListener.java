package com.drstrong.health.eventcenter.mq.consumer.assistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.eventcenter.feign.assistant.AssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 生成预警信息
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/1
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "assistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${assistant.warning.topic}", selectorExpression = "${assistant.warning.tag}", consumeMode = ConsumeMode.ORDERLY, consumerGroup = "${assistant.warning.group}")
public class RocketMQConsumerListener implements RocketMQListener<BaseMessage> {

    @Autowired
    private AssistantFeignClient assistantFeignClient;

    @Override
    public void onMessage(BaseMessage baseMessage) {
        log.info("【{}】---【assistant服务】---【生成预警信息】---请求体：{}", baseMessage.getMessageId(), JSON.toJSONString(baseMessage));
        assistantFeignClient.warningMessage(baseMessage);
        log.info("【{}】---【生成预警信息】---消费成功", baseMessage.getMessageId());
    }

}