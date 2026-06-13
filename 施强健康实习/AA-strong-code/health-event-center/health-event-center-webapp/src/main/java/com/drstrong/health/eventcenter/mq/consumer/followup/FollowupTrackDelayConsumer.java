package com.drstrong.health.eventcenter.mq.consumer.followup;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.FollowupCreateWorkOrderMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "followup", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(
        topic = "${bs.recommend.rocketmq.topic.followup.track.delay.topic}", selectorExpression = "${bs.recommend.rocketmq.tag.followup.track.delay.tag}", consumerGroup = "${bs.recommend.rocketmq.group.followup.track.delay.group}")
public class FollowupTrackDelayConsumer implements RocketMQListener<FollowupCreateWorkOrderMqMsg> {

    @Resource
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(FollowupCreateWorkOrderMqMsg mqMsg) {
        log.info("【{}】---【recommend服务】---【复诊跟踪延迟工单创建】---请求体：{}", mqMsg.getMessageId(), JSON.toJSONString(mqMsg));
        doctorAssistantFeignClient.createFollowupTrackWorkOrder(mqMsg);
        log.info("【{}】---【复诊跟踪延迟工单创建】---消费成功", mqMsg.getMessageId());

    }
}
