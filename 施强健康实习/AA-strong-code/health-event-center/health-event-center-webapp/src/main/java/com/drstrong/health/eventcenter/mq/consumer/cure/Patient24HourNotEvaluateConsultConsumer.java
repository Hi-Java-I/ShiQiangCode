package com.drstrong.health.eventcenter.mq.consumer.cure;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.CommonMqMsg;
import com.drstrong.health.eventcenter.feign.cure.CureFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 患者24小时未评价问诊
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/1
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "cure", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${cure.patient.24h.not.evaluate.consult.topic}", consumerGroup = "${cure.patient.24h.not.evaluate.consult.group}")
public class Patient24HourNotEvaluateConsultConsumer implements RocketMQListener<CommonMqMsg> {

    @Autowired
    private CureFeignClient cureFeignClient;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onMessage(CommonMqMsg msg) {
        log.info("【{}】---【cure服务】---【患者24小时未评价问诊】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        cureFeignClient.patient24HourNotEvaluateConsult(msg);
        log.info("【{}】---【患者24小时未评价问诊】---消费成功", msg.getMessageId());
    }
}
