package com.drstrong.health.eventcenter.mq.consumer.cure;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ConsultNotifyPayMsg;
import com.drstrong.health.eventcenter.feign.cure.CureFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 支付回调绑定医患关系
 *
 * @author zkp
 * @date 2022/11/29
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "cure", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${cure.consult.pay.callback.bind.topic}", consumerGroup = "${cure.consult.pay.callback.bind.group}")
public class PayCallbackBindConsumer implements RocketMQListener<ConsultNotifyPayMsg> {

    @Autowired
    private CureFeignClient cureFeignClient;

    @Override
    public void onMessage(ConsultNotifyPayMsg msg) {
        log.info("【{}】---【cure服务】---【支付回调绑定医患关系】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        cureFeignClient.payCallbackBind(msg);
        log.info("【{}】---【支付回调绑定医患关系】---消费成功", msg.getMessageId());
    }
}
