package com.drstrong.health.eventcenter.mq.consumer.patient;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.FillHealthInfoMqMsg;
import com.drstrong.health.common.mq.HealthInfoCheckMqMsg;
import com.drstrong.health.eventcenter.feign.patient.PatientFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 医患绑定 3h 建档校验
 *
 * @author zzw
 * @since 2022/12/27
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "patient", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${patient.health.info.3h-check.topic}" , selectorExpression = "${patient.health.info.3h-check.tag}",consumerGroup = "${patient.health.info.3h-check.group}")
public class HealthInfo3hCheckConsumer implements RocketMQListener<HealthInfoCheckMqMsg> {

    @Autowired
    private PatientFeignClient patientFeignClient;

    @Override
    public void onMessage(HealthInfoCheckMqMsg healthInfoCheckMqMsg) {
        log.info("【{}】---【patient服务】---【患者3h建档校验消息回调】---请求体：{}", healthInfoCheckMqMsg.getMessageId(), JSON.toJSONString(healthInfoCheckMqMsg));
        patientFeignClient.healthInfo3hCheck(healthInfoCheckMqMsg);
        log.info("【{}】---【患者3h建档校验消息回调】---消费成功", healthInfoCheckMqMsg.getMessageId());
    }
}
