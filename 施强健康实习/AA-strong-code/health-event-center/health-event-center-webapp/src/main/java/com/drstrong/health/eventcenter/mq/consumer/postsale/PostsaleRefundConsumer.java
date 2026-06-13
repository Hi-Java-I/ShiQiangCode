package com.drstrong.health.eventcenter.mq.consumer.postsale;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.postsale.PostsaleFeignClient;
import com.drstrong.health.payment.mq.model.RefundNotifyBusinessMsg;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @author JiaoYuSheng
 * @date 2021-12-27 15:43
 * @program health-mall-postsale
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "postsale", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${postsale.refund-notify.topic}", consumerGroup = "${postsale.refund-notify.group}")
@Slf4j
public class PostsaleRefundConsumer  implements RocketMQListener<RefundNotifyBusinessMsg> {

    @Autowired
    private PostsaleFeignClient postsaleFeignClient;

    @Override
    public void onMessage(RefundNotifyBusinessMsg message) {
        log.info("【{}】---【postsale服务】---【支付退款回调postsale】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        postsaleFeignClient.postsaleRefundConsumer(message);
        log.info("【{}】---【postsale服务】---【支付退款回调postsale】---消费成功：{}", message.getMessageId(), JSON.toJSONString(message));
    }
}
