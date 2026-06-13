package com.drstrong.health.eventcenter.mq.consumer.patient;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.CheckIsArchiveMqMsg;
import com.drstrong.health.eventcenter.feign.patient.PatientFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 预约单状态变为待开方、已完成3h后校验是否建档，生成预约病历工单
 * @author liping
 * @since 2023/08/30
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "patient", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${patient.check-is-archive.topic}",
        consumerGroup = "${patient.check-is-archive.group}")
public class CheckIsArchiveDelayMessageConsumer implements RocketMQListener<CheckIsArchiveMqMsg> {

    @Autowired
    private PatientFeignClient patientFeignClient;

    @Override
    public void onMessage(CheckIsArchiveMqMsg checkIsArchiveMqMsg) {
        log.info("【{}】---【patient服务】---【预约单状态变为待开方、已完成3h后校验是否建档，生成预约病历工单】---请求体：{}", checkIsArchiveMqMsg.getMessageId(), JSON.toJSONString(checkIsArchiveMqMsg));
        patientFeignClient.checkIsArchiveMsg(checkIsArchiveMqMsg);
        log.info("【{}】---【预约单状态变为待开方、已完成3h后校验是否建档，生成预约病历工单】---消费成功", checkIsArchiveMqMsg.getMessageId());
    }

}
