package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.workOrder.warningTip.WarningTipByPullingMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @author liping
 * @version 1.0
 * @title WarningTipByPullingConsumer
 * @description
 * @create 2023/11/15
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.pulling.warning.tip.topic}",
        consumerGroup = "${doctor.assistant.pulling.warning.tip.group}")
@Slf4j
public class WarningTipByPullingConsumer implements RocketMQListener<WarningTipByPullingMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(WarningTipByPullingMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【登录获取预警提示弹框】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.pullingWarningTip(message);
        log.info("【{}】---【登录获取预警提示弹框】---消费成功", message.getMessageId());
    }

}
