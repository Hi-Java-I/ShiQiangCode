package com.drstrong.health.eventcenter.mq.consumer.message;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.eventcenter.feign.message.MessageFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @author zws
 * 通知保存发送消费者
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "log", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${message.notice.topic}",
        selectorExpression = "${message.notice.doctor.tag}",
        consumerGroup = "${message.notice.group}",
        consumeMode = ConsumeMode.ORDERLY)
public class NoticeConsumerListener implements RocketMQListener<BaseMessage> {

    @Autowired
    private MessageFeignClient messageFeignClient;

    @Override
    public void onMessage(BaseMessage baseMessage) {
        log.info("【{}】---【message服务】---【通知消息保存记录】---请求体：{}", baseMessage.getMessageId(), JSON.toJSONString(baseMessage));
        messageFeignClient.doctorNoticeSend(baseMessage);
        log.info("【{}】---【通知消息保存记录】---消费成功", baseMessage.getMessageId());
    }
}
