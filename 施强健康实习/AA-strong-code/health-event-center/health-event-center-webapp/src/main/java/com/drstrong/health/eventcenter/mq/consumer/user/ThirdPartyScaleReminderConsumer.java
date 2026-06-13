package com.drstrong.health.eventcenter.mq.consumer.user;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ScaleReminderMqMsg;
import com.drstrong.health.common.mq.ThirdPartyScaleReminderMqMsg;
import com.drstrong.health.eventcenter.feign.user.UserFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 三方外部调用量表未填提醒
 *
 * @author xck
 * @date 2025/08/06
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "user", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${user.third.party.not.filled.remind.rocketmq.topic}", consumerGroup = "${user.third.party.not.filled.remind.rocketmq.group}")
public class ThirdPartyScaleReminderConsumer implements RocketMQListener<ThirdPartyScaleReminderMqMsg> {
    @Resource
    private UserFeignClient userFeignClient;

    @Override
    public void onMessage(ThirdPartyScaleReminderMqMsg msg) {
        log.info("【{}】---【user服务】---【三方外部调用量表未填提醒】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        userFeignClient.thirdPartyScaleReminder(msg);
        log.info("【{}】---【user服务】---【三方外部调用量表未填提醒】---消费成功", msg.getMessageId());
    }
}
