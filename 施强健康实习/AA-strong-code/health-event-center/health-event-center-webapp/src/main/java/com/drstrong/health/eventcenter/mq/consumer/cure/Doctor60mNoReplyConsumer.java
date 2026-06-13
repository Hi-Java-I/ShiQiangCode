package com.drstrong.health.eventcenter.mq.consumer.cure;


import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ConsultCureMqMsg;
import com.drstrong.health.eventcenter.feign.cure.CureFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 问诊开始后，处理医生60分钟未回复，通知医助：医生未响应患者的问诊
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/1
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "cure", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${cure.doctor.60m.no.reply.topic}", consumerGroup = "${cure.doctor.60m.no.reply.group}")
public class Doctor60mNoReplyConsumer implements RocketMQListener<ConsultCureMqMsg> {

    @Autowired
    private CureFeignClient cureFeignClient;

    @Override
    public void onMessage(ConsultCureMqMsg consultCureMqMsg) {
        log.info("【{}】---【cure服务】---【医生60分钟未回复,生成工单】---请求体：{}", consultCureMqMsg.getMessageId(), JSON.toJSONString(consultCureMqMsg));
        cureFeignClient.doctor60mNoReply(consultCureMqMsg);
        log.info("【{}】---【医生60分钟未回复,生成工单】---消费成功", consultCureMqMsg.getMessageId());
    }
}
