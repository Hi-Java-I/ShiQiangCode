package com.drstrong.health.eventcenter.mq.consumer.finance;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ScanCodeRewardMqMsg;
import com.drstrong.health.eventcenter.feign.finance.FinanceClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @Author: zsy
 * @Date: 2025/1/23 15:48
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "finance", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${new.five.data.determine.scan.code.reward.rocketmq.topic}", consumerGroup = "${new.five.data.determine.scan.code.reward.rocketmq.group}")
public class NewDataEffectiveScanConsumer implements RocketMQListener<ScanCodeRewardMqMsg> {

    @Autowired
    private FinanceClient financeClient;

    @Override
    public void onMessage(ScanCodeRewardMqMsg message) {
        log.info("【{}】---【finance服务】---【新五项数据-有效扫码判定】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        financeClient.newDataEffectiveScan(message);
        log.info("【{}】---【新五项数据-有效扫码判定】---消费成功", message.getMessageId());
    }

}