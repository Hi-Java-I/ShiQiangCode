package com.drstrong.health.eventcenter.mq.consumer.cure;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.DoctorAssistantMqMsg;
import com.drstrong.health.eventcenter.feign.cure.CureFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 医生1小时未接诊，触发工单
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/1
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "cure", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${cure.assistant.work.order.topic}", selectorExpression = "${cure.no.reply.complete.tag}", consumerGroup = "${cure.doctor.60m.no.reply.consult.group}")
public class Doctor60mNotReplyConsultConsumer implements RocketMQListener<DoctorAssistantMqMsg> {

    @Autowired
    private CureFeignClient cureFeignClient;

    @Override
    public void onMessage(DoctorAssistantMqMsg doctorAssistantMqMsg) {
        log.info("【{}】---【cure服务】---【医生1小时未接诊，触发工单】---请求体：{}", doctorAssistantMqMsg.getMessageId(), JSON.toJSONString(doctorAssistantMqMsg));
        cureFeignClient.doctor60mNotReplyConsult(doctorAssistantMqMsg);
        log.info("【{}】---【医生1小时未接诊，触发工单】---消费成功", doctorAssistantMqMsg.getMessageId());
    }
}
