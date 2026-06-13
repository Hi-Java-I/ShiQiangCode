package com.drstrong.health.eventcenter.mq.consumer.evaluation;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.PayNotifyBusinessMsg;
import com.drstrong.health.eventcenter.feign.evaluation.EvaluationClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;


/**
 * @author xushaohua
 * @return
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "evaluation", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${health.evaluation.rocketmq.topic.pennantCallback}",
        consumerGroup = "${health.evaluation.rocketmq.consumer-group.pennantCallback}")
public class PennantPayCallbackConsumer implements RocketMQListener<PayNotifyBusinessMsg> {

    @Autowired
    private EvaluationClient evaluationClient;

    @Override
    public void onMessage(PayNotifyBusinessMsg message) {
        log.info("【{}】---【evaluation服务】---【支付锦旗回调】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        evaluationClient.pennantRewardPayback(message);
        log.info("【{}】---【支付锦旗回调】---消费成功", message.getMessageId());
    }
}