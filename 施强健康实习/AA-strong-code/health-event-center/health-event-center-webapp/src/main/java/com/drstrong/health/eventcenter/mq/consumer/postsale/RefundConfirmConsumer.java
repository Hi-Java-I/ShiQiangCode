package com.drstrong.health.eventcenter.mq.consumer.postsale;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.postsale.PostsaleFeignClient;
import com.drstrong.health.postsale.mq.model.RefundConfirmMqEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @author JiaoYuSheng
 * @date 2022-01-10 15:54
 * @program health-mall-postsale
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "postsale", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${postsale.refund-notify-confirm.topic}", consumerGroup = "${postsale.refund-notify-confirm.group}")
@Slf4j
public class RefundConfirmConsumer  implements RocketMQListener<RefundConfirmMqEvent> {

    @Autowired
    private PostsaleFeignClient postsaleFeignClient;
    @Override
    public void onMessage(RefundConfirmMqEvent message) {
        log.info("【{}】---【postsale服务】---【退款确认】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        postsaleFeignClient.refundConfirmConsumer(message);
        log.info("【{}】---【postsale服务】---【退款确认】---消费成功：{}", message.getMessageId(), JSON.toJSONString(message));
    }
}
