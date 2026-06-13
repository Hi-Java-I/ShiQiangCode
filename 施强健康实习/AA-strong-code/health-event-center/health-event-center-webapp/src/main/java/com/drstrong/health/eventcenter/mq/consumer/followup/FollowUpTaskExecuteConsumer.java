package com.drstrong.health.eventcenter.mq.consumer.followup;


import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ActivityCyclePlanTaskMqMsg;
import com.drstrong.health.eventcenter.feign.followup.FollowupFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 随访计划执行
 *
 * @author zws
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "followup", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${followup.plan.execute.topic}", selectorExpression = "${followup.plan.execute.tag}", consumerGroup = "${followup.plan.execute.group}")
public class FollowUpTaskExecuteConsumer implements RocketMQListener<ActivityCyclePlanTaskMqMsg> {

    @Autowired
    private FollowupFeignClient followupFeignClient;

    @Override
    public void onMessage(ActivityCyclePlanTaskMqMsg activityCyclePlanTaskMqMsg) {
        log.info("【{}】---【doctor服务】---【随访计划执行】---请求体：{}", activityCyclePlanTaskMqMsg.getMessageId(), JSON.toJSONString(activityCyclePlanTaskMqMsg));
        followupFeignClient.followUpExecute(activityCyclePlanTaskMqMsg);
        log.info("【{}】---【随访计划执行】---消费成功", activityCyclePlanTaskMqMsg.getMessageId());
    }
}
