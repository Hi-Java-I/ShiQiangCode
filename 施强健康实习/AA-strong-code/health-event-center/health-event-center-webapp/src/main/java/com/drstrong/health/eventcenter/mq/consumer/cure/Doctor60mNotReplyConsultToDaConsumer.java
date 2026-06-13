package com.drstrong.health.eventcenter.mq.consumer.cure;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.CureNoReceptionMqMsg;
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
@RocketMQMessageListener(topic = "${cure.assistant.work.order.topic}", selectorExpression = "${cure.no.reply.complete.to.da.tag}", consumerGroup = "${cure.no.reply.complete.to.da.group}")
public class Doctor60mNotReplyConsultToDaConsumer implements RocketMQListener<CureNoReceptionMqMsg> {

    @Autowired
    private CureFeignClient cureFeignClient;

    @Override
    public void onMessage(CureNoReceptionMqMsg cureNoReceptionMqMsg) {
        log.info("【{}】---【cure服务】---【医生1小时未接诊，触发工单(健管)】---请求体：{}", cureNoReceptionMqMsg.getMessageId(), JSON.toJSONString(cureNoReceptionMqMsg));
        cureFeignClient.doctor60mNotReplyConsultToDa(cureNoReceptionMqMsg);
        log.info("【{}】---【医生1小时未接诊，触发工单(健管)】---消费成功", cureNoReceptionMqMsg.getMessageId());
    }
}
