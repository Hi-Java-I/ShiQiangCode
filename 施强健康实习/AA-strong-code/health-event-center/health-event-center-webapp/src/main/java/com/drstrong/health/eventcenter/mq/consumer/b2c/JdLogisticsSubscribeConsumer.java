package com.drstrong.health.eventcenter.mq.consumer.b2c;


import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.JdLogisticsMqMsg;
import com.drstrong.health.eventcenter.feign.b2c.B2cFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;


/**
 * 监听处理MQ中的物流信息订阅
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/7/29
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "b2c", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${b2c.jd.logistics.subscribe.topic}", consumerGroup = "${b2c.jd.logistics.subscribe.group}", consumeMode = ConsumeMode.ORDERLY)
public class JdLogisticsSubscribeConsumer implements RocketMQListener<JdLogisticsMqMsg> {

    @Autowired
    private B2cFeignClient b2cFeignClient;

    @Override
    public void onMessage(JdLogisticsMqMsg jdLogisticsMqMsg) {
        log.info("【{}】---【b2c服务】---【物流信息订阅】---请求体：{}", jdLogisticsMqMsg.getMessageId(), JSON.toJSONString(jdLogisticsMqMsg));
        b2cFeignClient.jdLogisticsSubscribe(jdLogisticsMqMsg);
        log.info("【{}】---【物流信息订阅】---消费成功", jdLogisticsMqMsg.getMessageId());
    }
}
