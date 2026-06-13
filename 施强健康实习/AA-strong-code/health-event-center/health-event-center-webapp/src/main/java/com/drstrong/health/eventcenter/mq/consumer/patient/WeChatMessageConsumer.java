package com.drstrong.health.eventcenter.mq.consumer.patient;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.WeChatMqMsg;
import com.drstrong.health.eventcenter.feign.patient.PatientFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 微信公众号小程序消息消费
 *
 * @author gujiadi@cnstrong.cn
 * @since 2022/7/28
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "patient", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${patient.wechat.topic}", consumerGroup = "${patient.wechat.group}")
public class WeChatMessageConsumer implements RocketMQListener<WeChatMqMsg> {

    @Autowired
    private PatientFeignClient patientFeignClient;

    @Override
    public void onMessage(WeChatMqMsg weChatMqMsg) {
        log.info("【{}】---【patient服务】---【微信公众号小程序消息回调发送】---请求体：{}", weChatMqMsg.getMessageId(), JSON.toJSONString(weChatMqMsg));
        patientFeignClient.weChatMessage(weChatMqMsg);
        log.info("【{}】---【微信公众号小程序消息回调发送】---消费成功", weChatMqMsg.getMessageId());
    }
}
