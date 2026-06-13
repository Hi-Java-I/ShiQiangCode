package com.drstrong.health.eventcenter.mq.consumer.im;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.constant.MqConstant;
import com.drstrong.health.common.mq.BatchSendMessage;
import com.drstrong.health.eventcenter.feign.im.ImFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @author liping
 * @since 2022/8/23
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "im", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${im.add.topic.bd-batch-send-msg}",
        selectorExpression = MqConstant.TAGID_BATCH_SEND,
        consumerGroup = "${im.add.consumer-group.bd-batch-send-msg}",
        consumeThreadMax = 1)
@Slf4j
public class BatchSendMsgConsumer implements RocketMQListener<BatchSendMessage> {

    @Autowired
    private ImFeignClient imFeignClient;

    @Override
    public void onMessage(BatchSendMessage message) {
        log.info("【{}】---【im服务】---【群发消息】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        imFeignClient.batchSendMessage(message);
        log.info("【{}】---【群发消息】---消费成功", message.getMessageId());
    }

}
