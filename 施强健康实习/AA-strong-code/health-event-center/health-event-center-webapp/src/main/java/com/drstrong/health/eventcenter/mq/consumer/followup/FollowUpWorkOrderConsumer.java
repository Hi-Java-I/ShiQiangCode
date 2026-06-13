package com.drstrong.health.eventcenter.mq.consumer.followup;


import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.DoctorAssistantMqMsg;
import com.drstrong.health.eventcenter.feign.followup.FollowupFeignClient;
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
@RocketMQMessageListener(topic = "${followup.plan.topic}", selectorExpression = "${followup.work.order.check.tag}", consumerGroup = "${followup.work.order.check.group}")
public class FollowUpWorkOrderConsumer implements RocketMQListener<DoctorAssistantMqMsg> {

    @Autowired
    private FollowupFeignClient followupFeignClient;

    @SneakyThrows
    @Override
    public void onMessage(DoctorAssistantMqMsg message) {
        log.info("【{}】---【followup服务】---【事件中心创建工单前校验】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        followupFeignClient.followUpWorkOrder(message);
        log.info("【{}】---【创建工单前校验】---消费成功", message.getMessageId());
    }

}
