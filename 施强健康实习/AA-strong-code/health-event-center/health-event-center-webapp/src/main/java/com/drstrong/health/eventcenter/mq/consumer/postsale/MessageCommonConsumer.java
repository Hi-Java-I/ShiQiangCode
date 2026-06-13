package com.drstrong.health.eventcenter.mq.consumer.postsale;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.postsale.PostsaleFeignClient;
import com.drstrong.health.postsale.mq.model.MessageCommonEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "postsale", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${postsale.mall-message-common.topic}", consumerGroup = "${postsale.mall-message-common.group}")
@Slf4j
public class MessageCommonConsumer  implements RocketMQListener<MessageCommonEvent> {

    @Autowired
    private PostsaleFeignClient postsaleFeignClient;

    @Override
    public void onMessage(MessageCommonEvent message) {
        log.info("【{}】---【postsale服务】---【发送工单或微信公众号消息】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        postsaleFeignClient.messageCommonConsumer(message);
        log.info("【{}】---【postsale服务】---【发送工单或微信公众号消息】---消费成功：{}", message.getMessageId(), JSON.toJSONString(message));
    }
}
