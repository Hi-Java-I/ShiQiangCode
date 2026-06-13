package com.drstrong.health.eventcenter.mq.consumer.postsale;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.postsale.PostsaleFeignClient;
import com.drstrong.health.postsale.mq.model.PrescriptionPostsaleStatusMqEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "postsale", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${postsale.prescription-postsale-status.topic}", consumerGroup = "${postsale.prescription-postsale-status.group}")
@Slf4j
public class PrescriptionPostsaleStatusConsumer implements RocketMQListener<PrescriptionPostsaleStatusMqEvent> {

    @Autowired
    private PostsaleFeignClient postsaleFeignClient;

    @Override
    public void onMessage(PrescriptionPostsaleStatusMqEvent message) {
        log.info("【{}】---【postsale服务】---【维护处方退款状态】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        postsaleFeignClient.prescriptionPostsaleStatusConsumer(message);
        log.info("【{}】---【postsale服务】---【维护处方退款状态】---消费成功：{}", message.getMessageId(), JSON.toJSONString(message));
    }
}
