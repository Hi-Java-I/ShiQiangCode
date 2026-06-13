package com.drstrong.health.eventcenter.mq.consumer.b2c;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ActivityPatientExitGroupMqMsg;
import com.drstrong.health.eventcenter.feign.b2c.B2cFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 临观西药处方发起售后患者退组
 * @author liping
 * @since 2023/3/30
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "b2c", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${b2c.rocketmq.topic.activity-exit-group-topic}",
        selectorExpression = "${b2c.rocketmq.tag.activity-postsale-exit-group-tag}",
        consumerGroup = "${b2c.rocketmq.group.activity-exit-group-group}",
        consumeMode = ConsumeMode.ORDERLY)
public class AcitvityExitGroupConsumer implements RocketMQListener<ActivityPatientExitGroupMqMsg>  {

    @Autowired
    private B2cFeignClient b2cFeignClient;

    @Override
    public void onMessage(ActivityPatientExitGroupMqMsg msg) {
        log.info("【{}】---【b2c服务】---【临观西药处方发起售后患者退组】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        b2cFeignClient.activityExitGroup(msg);
        log.info("【{}】---【b2c服务】---【临观西药处方发起售后患者退组】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
    }

}
