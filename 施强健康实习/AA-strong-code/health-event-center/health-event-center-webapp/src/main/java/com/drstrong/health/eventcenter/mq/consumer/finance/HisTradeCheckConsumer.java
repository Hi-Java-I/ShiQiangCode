package com.drstrong.health.eventcenter.mq.consumer.finance;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.finance.FinanceClient;
import com.drstrong.health.finance.mq.model.HisTradeCheckMessage;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "finance", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${finance.his.trade.check.topic}", consumerGroup = "${finance.his.trade.check.group}")
public class HisTradeCheckConsumer implements RocketMQListener<HisTradeCheckMessage> {

    @Autowired
    private FinanceClient financeClient;

    @Override
    public void onMessage(HisTradeCheckMessage hisTradeCheckMessage) {
        log.info("【{}】---【finance服务】---【费用结算对明细账】---请求体：{}", hisTradeCheckMessage.getMessageId(), JSON.toJSONString(hisTradeCheckMessage));
        financeClient.hisTradeCheck(hisTradeCheckMessage);
        log.info("【{}】---【费用结算对明细账】---消费成功", hisTradeCheckMessage.getMessageId());
    }
}
