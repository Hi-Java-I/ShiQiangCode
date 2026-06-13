package com.drstrong.health.eventcenter.mq.consumer.assistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.uaa.UserMessage;
import com.drstrong.health.eventcenter.feign.assistant.AssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 注销，清除销售用户信息
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/1
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "assistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${assistant.uaa.topic}", selectorExpression = "${assistant.uaa.logout.tag}", consumerGroup = "${assistant.uaa.logout.group}")
public class AssistantLogoutNotificationConsumer implements RocketMQListener<UserMessage> {

    @Autowired
    private AssistantFeignClient assistantFeignClient;

    @Override
    public void onMessage(UserMessage message) {
        log.info("【{}】---【assistant服务】---【注销，清除销售用户信息】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        assistantFeignClient.logoutNotification(message);
        log.info("【{}】---【注销，清除销售用户信息】---消费成功", message.getMessageId());
    }
}
