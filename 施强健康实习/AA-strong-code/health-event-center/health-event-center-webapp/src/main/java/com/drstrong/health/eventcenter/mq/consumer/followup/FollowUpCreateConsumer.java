package com.drstrong.health.eventcenter.mq.consumer.followup;


import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.CreatePlanMqMsg;
import com.drstrong.health.eventcenter.feign.followup.FollowupFeignClient;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 创建随访计划
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/2
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "followup", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${followup.plan.topic}", selectorExpression = "${followup.plan.create.tag}", consumerGroup = "${followup.plan.create.group}")
public class FollowUpCreateConsumer implements RocketMQListener<CreatePlanMqMsg> {

    @Autowired
    private FollowupFeignClient followupFeignClient;

    @SneakyThrows
    @Override
    public void onMessage(CreatePlanMqMsg message) {
        log.info("【{}】---【followup服务】---【创建随访计划】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        followupFeignClient.followUpCreate(message);
        log.info("【{}】---【创建随访计划】---消费成功", message.getMessageId());
    }
}
