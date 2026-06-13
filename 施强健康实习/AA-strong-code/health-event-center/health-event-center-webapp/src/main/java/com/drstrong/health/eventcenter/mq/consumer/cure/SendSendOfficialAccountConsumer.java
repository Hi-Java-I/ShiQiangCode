package com.drstrong.health.eventcenter.mq.consumer.cure;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.SendOfficialAccountListMqMsg;
import com.drstrong.health.eventcenter.feign.cure.CureFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 门诊复诊预约公众号提醒
 * @Author: zsy
 * @Date: 2024/11/14 19:21
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "cure", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${health.cure.official.account.topic}", consumerGroup = "${health.cure.official.account.group}")
public class SendSendOfficialAccountConsumer implements RocketMQListener<SendOfficialAccountListMqMsg> {

    @Autowired
    private CureFeignClient cureFeignClient;

    @Override
    public void onMessage(SendOfficialAccountListMqMsg message) {
        log.info("【{}】---【health-cure服务】---【门诊复诊预约公众号提醒】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        cureFeignClient.sendSendOfficialAccountMessage(message);
        log.info("【{}】---【门诊复诊预约公众号提醒】---消费成功", message.getMessageId());
    }

}
