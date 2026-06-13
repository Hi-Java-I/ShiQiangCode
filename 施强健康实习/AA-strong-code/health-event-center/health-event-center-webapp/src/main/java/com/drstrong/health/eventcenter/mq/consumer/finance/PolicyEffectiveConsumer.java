package com.drstrong.health.eventcenter.mq.consumer.finance;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.workOrder.PolicyEffectiveTaskMqMsg;
import com.drstrong.health.eventcenter.feign.finance.FinanceClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;


@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "finance", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${finance.policy.task.effective.topic}",
        consumerGroup = "${finance.policy.task.effective.group}")
public class PolicyEffectiveConsumer implements RocketMQListener<PolicyEffectiveTaskMqMsg> {

    @Autowired
    private FinanceClient financeClient;

    @Override
    public void onMessage(PolicyEffectiveTaskMqMsg message) {
        log.info("【{}】---【finance服务】---【政策中心处理政策预约生效】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        financeClient.policyEffectiveTask(message);
        log.info("【{}】---【政策中心处理政策预约生效】---消费成功", message.getMessageId());
    }
}
