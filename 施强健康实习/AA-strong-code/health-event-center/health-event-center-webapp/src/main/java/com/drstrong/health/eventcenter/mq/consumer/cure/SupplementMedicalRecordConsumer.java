package com.drstrong.health.eventcenter.mq.consumer.cure;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.workOrder.business.SupplementMedicalRecordCreateMqMsg;
import com.drstrong.health.eventcenter.feign.cure.CureFeignClient;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "cure", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${cure.supplement.medical.record}",
        consumerGroup = "${cure.supplement.medical.record.group}")
public class SupplementMedicalRecordConsumer implements RocketMQListener<SupplementMedicalRecordCreateMqMsg> {

    @Autowired
    private CureFeignClient cureFeignClient;

    @Override
    public void onMessage(SupplementMedicalRecordCreateMqMsg message) {
        log.info("【{}】---【cure服务】---【补充诊疗记录判断】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        cureFeignClient.supplementMedicalRecord(message);
        log.info("【{}】---【补充诊疗记录判断】---消费成功", message.getMessageId());
    }

}
