package com.drstrong.health.eventcenter.mq.consumer.product;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.product.AgreementToolFeignClient;
import com.drstrong.health.product.mq.model.product.AgreementTaskInvalidEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 协定方校验待办24h失效MQ处理类
 *
 * @author huang
 * @date 2024/5/6 14:37
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "product", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${product.agreement.invalid.topic}", selectorExpression = "${product.agreement.invalid.tag}", consumerGroup = "${product.agreement.invalid.group}")
public class AgreementTaskInvalidEventConsumer implements RocketMQListener<AgreementTaskInvalidEvent> {

    @Autowired
    private AgreementToolFeignClient agreementToolFeignClient;

    @Override
    public void onMessage(AgreementTaskInvalidEvent agreementTaskInvalidEvent) {
        log.info("【{}】---【product服务】---【协定方校验待办24h失效】---请求体：{}", agreementTaskInvalidEvent.getMessageId(), JSON.toJSONString(agreementTaskInvalidEvent));
        agreementToolFeignClient.invalidAgreementTask(agreementTaskInvalidEvent.getTaskId());
        log.info("【{}】---【协定方校验待办24h失效】---消费成功", agreementTaskInvalidEvent.getMessageId());
    }

}
