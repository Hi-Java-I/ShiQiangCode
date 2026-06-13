package com.drstrong.health.eventcenter.mq.consumer.user;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ActivityScaleRecordRemindMqMsg;
import com.drstrong.health.eventcenter.feign.user.UserFeignClient;
import com.drstrong.health.user.api.ActivityProjectScaleRecordFacade;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 项目活动量表 consumer
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:46 2025/3/18
 * @description ：项目活动量表 consumer
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "user", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${user.activity.scale.record.remind.topic}",  consumerGroup = "${user.activity.scale.record.remind.group}")
public class ActivityScaleRecordConsumer implements RocketMQListener<ActivityScaleRecordRemindMqMsg> {

    @Autowired
    private UserFeignClient userFeignClient;

    @Override
    public void onMessage(ActivityScaleRecordRemindMqMsg msg) {
        log.info("【{}】---【user服务】---【量表填写提醒】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        userFeignClient.activityScaleRecordRemind(msg);
        log.info("【{}】---【user服务】---【量表填写提醒】---消费成功", msg.getMessageId());
    }
}
