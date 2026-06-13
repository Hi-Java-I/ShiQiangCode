package com.drstrong.health.eventcenter.mq.consumer.postsale;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.postsale.PostsaleFeignClient;
import com.drstrong.health.postsale.mq.model.PostsaleLogMqEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "postsale", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${postsale.log.topic}", consumerGroup = "${postsale.log.group}")
@Slf4j
public class LogConsumer implements RocketMQListener<PostsaleLogMqEvent> {

    @Autowired
    private PostsaleFeignClient postsaleFeignClient;

    @Override
    public void onMessage(PostsaleLogMqEvent message) {
        log.info("【{}】---【postsale服务】---【新增售后日志】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        postsaleFeignClient.logConsumer(message);
        log.info("【{}】---【postsale服务】---【新增售后日志】---消费成功：{}", message.getMessageId(), JSON.toJSONString(message));
    }
}
