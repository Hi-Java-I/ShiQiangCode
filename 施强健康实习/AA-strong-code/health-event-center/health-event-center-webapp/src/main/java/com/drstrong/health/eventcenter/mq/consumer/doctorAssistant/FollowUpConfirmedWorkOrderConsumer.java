package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;


import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.FollowupPlanToBeConfirmedMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 创建工单前校验
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/2
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "followup", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.work.order.topic}", selectorExpression = "${followup.generate_followup_confirmed_work_order.tag}", consumerGroup = "${followup.generate_followup_confirmed_work_order.group}")
public class FollowUpConfirmedWorkOrderConsumer implements RocketMQListener<FollowupPlanToBeConfirmedMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @SneakyThrows
    @Override
    public void onMessage(FollowupPlanToBeConfirmedMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【生成医助随访待确认工单】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.createFollowupPlanConfirmedWorkOrder(message);
        log.info("【{}】---【创建工单前校验】---消费成功", message.getMessageId());
    }

}
