package com.drstrong.health.eventcenter.mq.consumer.finance;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.CalculateTriggerMsg;
import com.drstrong.health.eventcenter.feign.finance.FinanceClient;
import com.drstrong.health.eventtrace.mq.model.GeneralMessage;
import com.drstrong.health.finance.model.request.OrgChangeRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;


/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/2/9 14:59
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "finance", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${finance.calculate.trigger.topic}",
        consumerGroup = "${finance.calculate.trigger.group}")
public class CalculateTriggerConsumer implements RocketMQListener<GeneralMessage> {
    @Autowired
    private FinanceClient financeClient;

    @Override
    public void onMessage(GeneralMessage message) {
        log.info("【{}】---【finance服务】---【结算中心触发计算】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        financeClient.calculateTrigger(message);
        log.info("【{}】---【结算中心触发计算】---消费成功", message.getMessageId());
    }
}
