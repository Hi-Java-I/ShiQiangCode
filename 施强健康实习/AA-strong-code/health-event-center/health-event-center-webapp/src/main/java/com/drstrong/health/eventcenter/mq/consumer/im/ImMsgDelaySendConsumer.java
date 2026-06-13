package com.drstrong.health.eventcenter.mq.consumer.im;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ImMsgDelaySendMqMsg;
import com.drstrong.health.eventcenter.feign.im.ImFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author huangpeng
 * @description ImMsgDelaySendConsumer
 * @since 2024/7/10
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "im", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${im.send.delay.msg.topic}", selectorExpression = "${im.send.delay.msg.tag}", consumerGroup = "${im.send.delay.msg.group}")
public class ImMsgDelaySendConsumer implements RocketMQListener<ImMsgDelaySendMqMsg> {

    @Resource
    private ImFeignClient imFeignClient;

    @Override
    public void onMessage(ImMsgDelaySendMqMsg imMsgDelaySendMqMsg) {
        log.info("【{}】---【im服务】---【延迟发送消息】---请求体：{}", imMsgDelaySendMqMsg.getMessageId(), JSON.toJSONString(imMsgDelaySendMqMsg));
        imFeignClient.sendDelayMsg(imMsgDelaySendMqMsg);
        log.info("【{}】---【延迟发送消息】---消费成功", imMsgDelaySendMqMsg.getMessageId());
    }
}
