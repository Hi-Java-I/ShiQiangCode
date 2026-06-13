package com.drstrong.health.eventcenter.mq.consumer.cure;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ReduceConsultTimesMqMsg;
import com.drstrong.health.eventcenter.feign.cure.CureFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;


@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "cure", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${cure.consult.reduce.times.topic}", consumerGroup = "${cure.consult.reduce.times.group}")
public class ReduceConsultTimesConsumer implements RocketMQListener<ReduceConsultTimesMqMsg> {

    @Autowired
    private CureFeignClient cureFeignClient;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onMessage(ReduceConsultTimesMqMsg reduceConsultTimesMqMsg) {
        log.info("【{}】---【cure服务】---【同步付费问诊服务IM次数】---请求体：{}", reduceConsultTimesMqMsg.getMessageId(), JSON.toJSONString(reduceConsultTimesMqMsg));
        cureFeignClient.syncConsultTimes(reduceConsultTimesMqMsg);
        log.info("【{}】---【同步付费问诊服务IM次数】---消费成功", reduceConsultTimesMqMsg.getMessageId());
    }
}
