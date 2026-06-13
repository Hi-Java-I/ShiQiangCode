package com.drstrong.health.eventcenter.mq.consumer.followupEngine;


import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.FuFollowupSendMqMsg;
import com.drstrong.health.eventcenter.feign.followupEngine.FollowupEngineFeignClient;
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
 * @author xushaohua@cnstrong.cn
 * @date 2023/7/27
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "followupEngine", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${engine.followup.plan.send.topic}", selectorExpression = "${engine.followup.plan_send.tag}", consumerGroup = "${engine.followup.plan_send.group}")
public class FollowupPlanSendConsumer implements RocketMQListener<FuFollowupSendMqMsg> {

    @Autowired
    private FollowupEngineFeignClient followupEngineFeignClient;

    @SneakyThrows
    @Override
    public void onMessage(FuFollowupSendMqMsg message) {
        log.info("【{}】---【followup-engine服务】---【发送随访计划】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        followupEngineFeignClient.followupPlanSend(message);
        log.info("【{}】---【followup-engine发送随访计划】---消费成功", message.getMessageId());
    }
}
