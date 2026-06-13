package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.PostsaleOrderInvalidEventMqMsg;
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
@RocketMQMessageListener(topic = "${postsale.order.invalid.topic}", selectorExpression = "${postsale.order.invalid.tag}", consumerGroup = "${postsale.order.invalid.group}")
public class PostSaleOrderInvalidEventConsumer implements RocketMQListener<PostsaleOrderInvalidEventMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;
    @Override
    public void onMessage(PostsaleOrderInvalidEventMqMsg postsaleOrderInvalidEventMqMsg) {
        log.info("【{}】---【doctor-assistant服务】---【处理售后订单失效】---请求体：{}", postsaleOrderInvalidEventMqMsg.getMessageId(), JSON.toJSONString(postsaleOrderInvalidEventMqMsg));
        doctorAssistantFeignClient.postSaleOrderInvalidEvent(postsaleOrderInvalidEventMqMsg);
        log.info("【{}】---【doctor-assistant服务】---【处理售后订单失效】--- 消费成功", postsaleOrderInvalidEventMqMsg.getMessageId());
    }
}
