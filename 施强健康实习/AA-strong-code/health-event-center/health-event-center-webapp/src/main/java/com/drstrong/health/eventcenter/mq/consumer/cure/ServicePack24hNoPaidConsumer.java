package com.drstrong.health.eventcenter.mq.consumer.cure;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ServicePackMqMsg;
import com.drstrong.health.eventcenter.feign.cure.CureFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 处理24小时未支付服务包的订单
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/1
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "cure", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${cure.service.pack.24.auto.close.topic}", consumerGroup = "${cure.service.pack.24.auto.close.group}")
public class ServicePack24hNoPaidConsumer implements RocketMQListener<ServicePackMqMsg> {
    @Autowired
    private CureFeignClient cureFeignClient;

    @Override
    public void onMessage(ServicePackMqMsg msg) {
        log.info("【{}】---【cure服务】---【处理24小时未支付服务包的订单】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        cureFeignClient.servicePack24hNoPaid(msg);
        log.info("【{}】---【处理24小时未支付服务包的订单】---消费成功", msg.getMessageId());
    }
}
