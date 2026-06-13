package com.drstrong.health.eventcenter.mq.consumer.cure;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.CureNoReceptionMqMsg;
import com.drstrong.health.common.mq.LoginMedicalGuideMqMsg;
import com.drstrong.health.eventcenter.feign.cure.CureFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 15min医生未接诊发送消息
 *
 * @author zkp
 * @date 2023/02/06
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "cure", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${cure.no.reception.message.topic}", consumerGroup = "${cure.no.reception.message.group}")
public class NoReceptionMessageConsumer implements RocketMQListener<CureNoReceptionMqMsg> {

    @Autowired
    private CureFeignClient cureFeignClient;

    @Override
    public void onMessage(CureNoReceptionMqMsg msg) {
        log.info("【{}】---【cure服务】---【15min医生未接诊发送消息】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        cureFeignClient.noReceptionCheck(msg);
        log.info("【{}】---【15min医生未接诊发送消息】---消费成功", msg.getMessageId());
    }
}
