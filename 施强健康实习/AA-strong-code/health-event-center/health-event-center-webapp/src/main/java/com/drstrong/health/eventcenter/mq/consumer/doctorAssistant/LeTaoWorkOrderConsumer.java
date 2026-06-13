package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.assistant.LeTaoWorkOrderMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author huangpeng
 * @description 异步查询工单列表
 * @since 2024/6/14
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.leTao.workOrder.topic}",
        selectorExpression = "${doctor.assistant.leTao.workOrder.tag}",
        consumerGroup = "${doctor.assistant.leTao.workOrder.group}")
public class LeTaoWorkOrderConsumer implements RocketMQListener<LeTaoWorkOrderMqMsg> {

    @Resource
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(LeTaoWorkOrderMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【异步查询工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.doGetAsynWorkOrderPageList(message);
        log.info("【{}】---【doctor-assistant服务】---【异步查询工单】---消费成功", message.getMessageId());
    }
}
