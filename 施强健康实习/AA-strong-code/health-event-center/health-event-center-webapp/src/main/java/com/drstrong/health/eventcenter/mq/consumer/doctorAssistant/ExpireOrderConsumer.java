package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.DoctorAssistantMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 取消作废工单
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/3
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.work.order.topic}", selectorExpression = "${doctor.assistant.work.order.expire.tag}", consumerGroup = "${doctor.assistant.work.order.expire.group}")
public class ExpireOrderConsumer implements RocketMQListener<DoctorAssistantMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(DoctorAssistantMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【取消作废工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.expireOrder(message);
        log.info("【{}】---【取消作废工单】---消费成功", message.getMessageId());
    }

}
