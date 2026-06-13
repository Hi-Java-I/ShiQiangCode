package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;


import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ScheduleHandleMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * bd换绑日程处理
 *
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${cms.ad_schedule_theme.topic}", selectorExpression = "${cms.schedule_handle.tag}", consumerGroup = "${cms.schedule_handle.group}")
public class BdScheduleHandleConsumer implements RocketMQListener<ScheduleHandleMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(ScheduleHandleMqMsg scheduleHandleMqMsg) {
        log.info("【{}】---【doctor-assistant服务】---【bd日程处理】---请求体：{}", scheduleHandleMqMsg.getMessageId(), JSON.toJSONString(scheduleHandleMqMsg));
        doctorAssistantFeignClient.bdScheduleHandle(scheduleHandleMqMsg);
        log.info("【{}】---【bd日程处理】---消费成功", scheduleHandleMqMsg.getMessageId());
    }
}
