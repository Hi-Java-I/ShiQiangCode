package com.drstrong.health.eventcenter.mq.consumer.user;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ScaleReminderMqMsg;
import com.drstrong.health.common.mq.WomenReachSendPartitionMqMsg;
import com.drstrong.health.eventcenter.feign.user.UserFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 职业女性触达量表短信发放
 *
 * @author zhangzhenwu
 * @date 2025/03/14
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "user", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${event.user.women.send.msg.require.send.topic:topId_send_women_reach}", consumerGroup = "${event.user.women.send.msg.require.send.group:gId_send_women_reach}")
public class WomenReachMsgSendConsumer implements RocketMQListener<WomenReachSendPartitionMqMsg> {

    @Resource
    private UserFeignClient userFeignClient;

    @Override
    public void onMessage(WomenReachSendPartitionMqMsg msg) {
        log.info("【{}】---【user服务】---【职业女性触达量表短信发放】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        userFeignClient.womenReachSendMsg(msg);
        log.info("【{}】---【职业女性触达量表短信发放】---消费成功", msg.getMessageId());
    }
}
