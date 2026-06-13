package com.drstrong.health.eventcenter.mq.consumer.im;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.AddChatSummaryLogMqMsg;
import com.drstrong.health.eventcenter.feign.im.ImFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 添加聊天小结记录
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/2
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "im", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${im.add.chat.summary.notice.topic}", consumerGroup = "${im.add.chat.summary.notice.group}")
public class AddChatSummaryConsumer implements RocketMQListener<AddChatSummaryLogMqMsg> {

    @Autowired
    private ImFeignClient imFeignClient;

    @Override
    public void onMessage(AddChatSummaryLogMqMsg message) {
        log.info("【{}】---【im服务】---【添加聊天小结记录】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        imFeignClient.addChatSummary(message);
        log.info("【{}】---【添加聊天小结记录】---消费成功", message.getMessageId());
    }

}
