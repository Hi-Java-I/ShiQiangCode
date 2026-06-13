package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.PostsaleOrderCurativeeffectInvalidEventMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${postsale.order.curativeeffect.invalid.topic}", selectorExpression = "${postsale.order.curativeeffect.invalid.tag}", consumerGroup = "${postsale.order.curativeeffect.invalid.group}")
public class PostSaleCurativeEffectOrderInvalidEventConsumer implements RocketMQListener<PostsaleOrderCurativeeffectInvalidEventMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;
    @Override
    public void onMessage(PostsaleOrderCurativeeffectInvalidEventMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【处理售后疗效跟踪/反馈卡片和订单失效】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.postSaleOrderCurativeEffectInvalidEvent(message);
        log.info("【{}】---【doctor-assistant服务】---【处理售后疗效跟踪/反馈卡片和订单失效】--- 消费成功", message.getMessageId());
    }
}
