package com.drstrong.health.eventcenter.mq.consumer.assistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ApprovalProcessMqMsg;
import com.drstrong.health.common.mq.AssistantNoticeMqMsg;
import com.drstrong.health.eventcenter.feign.assistant.AssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 同步生成通知
 *
 * @author zkp
 * @date 2023/3/28
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "assistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${assistant.sync.notice.topic}", consumeMode = ConsumeMode.ORDERLY, consumerGroup = "${assistant.sync.notice.group}")
public class SyncNoticeConsumer implements RocketMQListener<AssistantNoticeMqMsg> {

    @Autowired
    private AssistantFeignClient assistantFeignClient;

    @Override
    public void onMessage(AssistantNoticeMqMsg baseMessage) {
        log.info("【{}】---【assistant服务】---【同步生成通知信息】---请求体：{}", baseMessage.getMessageId(), JSON.toJSONString(baseMessage));
        assistantFeignClient.generateNotice(baseMessage);
    }


}