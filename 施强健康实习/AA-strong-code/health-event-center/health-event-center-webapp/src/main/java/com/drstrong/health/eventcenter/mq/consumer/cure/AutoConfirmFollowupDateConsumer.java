package com.drstrong.health.eventcenter.mq.consumer.cure;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.AutoConfirmFollowupDateMsg;
import com.drstrong.health.eventcenter.feign.cure.CureFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "cure", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${recommend.followup.date.delay.topic}", consumerGroup = "${recommend.followup.date.delay.group}")
public class AutoConfirmFollowupDateConsumer implements RocketMQListener<AutoConfirmFollowupDateMsg> {

    @Resource
    private CureFeignClient cureFeignClient;

    @Override
    public void onMessage(AutoConfirmFollowupDateMsg autoConfirmFollowupDateMsg) {
        log.info("【{}】---【cure服务】---【自动确认复诊日期】---请求体：{}", autoConfirmFollowupDateMsg.getMessageId(), JSON.toJSONString(autoConfirmFollowupDateMsg));
        cureFeignClient.autoConfirmFollowupDate(autoConfirmFollowupDateMsg);
        log.info("【{}】---【自动确认复诊日期】---消费成功", autoConfirmFollowupDateMsg.getMessageId());
    }
}
