package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.FollowupPlanToBeConfirmedMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import com.drstrong.health.eventcenter.feign.followup.FollowupFeignClient;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "followup", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(consumeThreadMax = 2, topic = "${followup.plan.topic}", selectorExpression = "${rocketmq.followup.tag.tagId_efficacyTracking}", consumerGroup = "${followup.generate_efficacyTracking_work_order.group}")
public class EfficacyTrackingConsumer implements RocketMQListener<FollowupPlanToBeConfirmedMqMsg> {

    @Autowired
    FollowupFeignClient followupFeignClient;

    @SneakyThrows
    @Override
    public void onMessage(FollowupPlanToBeConfirmedMqMsg message) {
        log.info("【{}】---【follow 服务】---【生成疗效随访工单校验】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        followupFeignClient.efficacyTrackingWorkOrder(message);
        log.info("【{}】---【创建工单前校验】---消费成功", message.getMessageId());
    }
}
