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
 * 超过2h预约单未联系
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/1
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "cure", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${cure.appointment.not.contacted.topic}", consumerGroup = "${cure.appointment.not.contacted.group}")
public class Appointment2hNotContactedConsumer implements RocketMQListener<DoctorAssistantMqMsg> {

    @Autowired
    private CureFeignClient cureFeignClient;

    @Override
    public void onMessage(DoctorAssistantMqMsg doctorAssistantMqMsg) {
        log.info("【{}】---【cure服务】---【超过2h预约单未联系】---请求体：{}", doctorAssistantMqMsg.getMessageId(), JSON.toJSONString(doctorAssistantMqMsg));
        cureFeignClient.appointment2hNotContacted(doctorAssistantMqMsg);
        log.info("【{}】---【超过2h预约单未联系】---消费成功", doctorAssistantMqMsg.getMessageId());
    }
}

