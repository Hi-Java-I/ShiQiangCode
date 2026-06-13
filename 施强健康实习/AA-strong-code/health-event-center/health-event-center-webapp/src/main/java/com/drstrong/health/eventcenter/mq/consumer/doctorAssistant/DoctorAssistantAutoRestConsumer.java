package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.DoctorAssistantRestMsg;
import com.drstrong.health.common.uaa.DoctorAssistant24hLogOutUserMessage;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 医助自动休息消费者
 *
 * @Author ：leonis wu
 * @Date ： Created in 10:43 2024/9/2
 * @Description：医助自动休息消费者
 * @Modified By：
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${rocketmq.doctor.assistant.auto.rest.topic}", consumerGroup = "${rocketmq.doctor.assistant.auto.rest.group}")
public class DoctorAssistantAutoRestConsumer  implements RocketMQListener<DoctorAssistantRestMsg> {

    @Resource
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(DoctorAssistantRestMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【医生助手自动休息操作】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.doctorAssistantRest(message);
        log.info("【{}】---【doctor-assistant服务】---【医生助手自动休息操作】---消费成功", message.getMessageId());
    }
}
