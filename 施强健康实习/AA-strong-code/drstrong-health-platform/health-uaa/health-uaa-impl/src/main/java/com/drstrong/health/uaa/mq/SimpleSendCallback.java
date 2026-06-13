package com.drstrong.health.uaa.mq;

import org.apache.rocketmq.client.producer.SendCallback;
import org.apache.rocketmq.client.producer.SendResult;
import org.slf4j.Logger;

import static org.slf4j.LoggerFactory.getLogger;

public class SimpleSendCallback implements SendCallback {

    private static final Logger logger = getLogger(SimpleSendCallback.class);

    private String topic;

    public SimpleSendCallback(String topic) {
        this.topic = topic;
    }

    @Override
    public void onSuccess(SendResult sendResult) {
        logger.debug("topic:{},消息id:{},status:{}", topic, sendResult.getMsgId(), sendResult.getSendStatus());
    }

    @Override
    public void onException(Throwable throwable) {
        logger.error("{}发送消息异常", topic, throwable);
    }
}
