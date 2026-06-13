package com.drstrong.health.eventcenter.mq.consumer.recommend;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.SignForAssistantCreateMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author huangpeng
 * @description CreateSignForEventConsumer
 * @since 2024/7/2
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "recommend", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.work.order.event.topic}",
        selectorExpression = "${bs.recommend.signFor.assistant.create.event.tag}",
        consumerGroup = "${bs.recommend.signFor.assistant.create.event.group}")
public class CreateSignForEventConsumer implements RocketMQListener<SignForAssistantCreateMqMsg> {

    @Resource
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(SignForAssistantCreateMqMsg signForAssistantCreateMqMsg) {
        log.info("【{}】---【recommend服务】---【订单签收推送监管签收工单创建事件的消息】--- 请求体:{}", signForAssistantCreateMqMsg.getMessageId(), JSON.toJSONString(signForAssistantCreateMqMsg));
        doctorAssistantFeignClient.signForAssistantCreateMqMsg(signForAssistantCreateMqMsg);
        log.info("【{}】---【recommend服务】---【订单签收推送监管签收工单创建事件的消息】--- 消费成功", signForAssistantCreateMqMsg.getMessageId());
    }

}
