package com.drstrong.health.eventcenter.mq.consumer.user;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ActivityScaleRecordRemindMqMsg;
import com.drstrong.health.common.mq.UserSendGnqScaleResultMqMsg;
import com.drstrong.health.eventcenter.feign.user.UserFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 发送更年期结果消息 consumer
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:46 2025/3/18
 * @description ：发送更年期结果消息 consumer
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "user", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${user.consumer.gnq.scale.result.msg.topic:topId_send_gnq_result_msg}",  consumerGroup = "${user.consumer.send.gnq.scale.result.msg.group:gId_send_gnq_result_msg}")
public class ActivitySendScaleResultConsumer implements RocketMQListener<UserSendGnqScaleResultMqMsg> {

    @Autowired
    private UserFeignClient userFeignClient;

    @Override
    public void onMessage(UserSendGnqScaleResultMqMsg msg) {
        log.info("【{}】---【user服务】---【发送更年期结果消息】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        userFeignClient.sendGnqScaleResultToMsg(msg);
        log.info("【{}】---【user服务】---【发送更年期结果消息】---消费成功", msg.getMessageId());
    }
}
