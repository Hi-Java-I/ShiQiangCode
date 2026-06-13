package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.uaa.UserMessage;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 发送用户登录通知，切换坐班状态
 * <> 该事件已经被禁用，由于event_center没有灰度，暂时留着，请使用 NewLoginNotificationConsumer </>
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/3
 */
@Deprecated
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${work.order.uaa.notification.topic}", selectorExpression = "${work.order.uaa.login.tag}", consumerGroup = "${doctor.assistant.uaa.notification.login.group}")
public class LoginNotificationConsumer implements RocketMQListener<UserMessage> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(UserMessage message) {
        log.info("【{}】---【doctor-assistant服务】---【发送用户登录通知，切换坐班状态】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.loginNotification(message);
        log.info("【{}】---【发送用户登录通知，切换坐班状态】---消费成功", message.getMessageId());
    }
}
