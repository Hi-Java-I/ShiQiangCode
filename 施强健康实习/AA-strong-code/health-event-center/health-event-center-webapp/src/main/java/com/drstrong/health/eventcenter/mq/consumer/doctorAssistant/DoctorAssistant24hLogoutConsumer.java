package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.uaa.DoctorAssistant24hLogOutUserMessage;
import com.drstrong.health.common.uaa.mq.UaaMqConstants;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @author liping
 * @since 2023/3/14
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = UaaMqConstants.UAA_DOCTOR_ASSISTANT_24H_LOGOUT_TOPIC,
        consumerGroup = UaaMqConstants.UAA_DOCTOR_ASSISTANT_24H_LOGOUT_GROUP)
public class DoctorAssistant24hLogoutConsumer implements RocketMQListener<DoctorAssistant24hLogOutUserMessage>  {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(DoctorAssistant24hLogOutUserMessage message) {
        log.info("【{}】---【doctor-assistant服务】---【医生助手登录有效时间24小时，超时后自动登出，切换坐班状态，重新分配工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.doctorAssistant24hLogoutNotification(message);
        log.info("【{}】---【医生助手登录有效时间24小时，超时后自动登出，切换坐班状态，重新分配工单】---消费成功", message.getMessageId());
    }

}
