package com.drstrong.health.eventcenter.mq.consumer.doctor;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.DoctorAssistantMqMsg;
import com.drstrong.health.eventcenter.feign.doctor.DoctorFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 用药周期结束后24h发送疗效跟踪表
 *
 * @author gujiadi@cnstrong.cn
 * @since 2022/7/28
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctor", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.work.order.topic}", selectorExpression = "${doctor.efficacy.tracking.event.tag}", consumerGroup = "${doctor.efficacy.tracking.event.group}")
public class CurativeEffectConsumer implements RocketMQListener<DoctorAssistantMqMsg> {

    @Autowired
    private DoctorFeignClient doctorFeignClient;

    @Override
    public void onMessage(DoctorAssistantMqMsg doctorAssistantMqMsg) {
        log.info("【{}】---【doctor服务】---【用药周期结束后24h发送疗效跟踪表】---请求体：{}", doctorAssistantMqMsg.getMessageId(), JSON.toJSONString(doctorAssistantMqMsg));
        doctorFeignClient.curativeEffect(doctorAssistantMqMsg);
        log.info("【{}】---【用药周期结束后24h发送疗效跟踪表】---消费成功", doctorAssistantMqMsg.getMessageId());
    }
}
