package com.drstrong.health.eventcenter.mq.consumer.recommend;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.SignForCompleteMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "recommend", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.work.order.event.topic}",
        selectorExpression = "${bs.recommend.signFor.complete.event.tag}",
        consumerGroup = "${bs.recommend.signFor.complete.event.group}")
public class SignForCompleteConsumer implements RocketMQListener<SignForCompleteMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(SignForCompleteMqMsg message) {
        log.info("【{}】---【recommend服务】---【健管签收工单完成事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.signForCompleteMqMsg(message);
        log.info("【{}】---【健管签收工单完成事件】---消费成功", message.getMessageId());
    }

}
