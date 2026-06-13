package com.drstrong.health.eventcenter.mq.consumer.finance;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.EffectiveScanAuditMqMsg;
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
@RocketMQMessageListener(topic = "${finance.effective.scan.audit.topic}",
        consumerGroup = "${finance.effective.scan.audit.group}")
public class EffectiveScanAuditConsumer implements RocketMQListener<EffectiveScanAuditMqMsg> {

    @Autowired
    private FinanceClient financeClient;

    @Override
    public void onMessage(EffectiveScanAuditMqMsg message) {
        log.info("【{}】---【finance服务】---【有效扫码审核】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        financeClient.systemEffectiveScanAudit(message);
        log.info("【{}】---【有效扫码审核】---消费成功", message.getMessageId());
    }

}
