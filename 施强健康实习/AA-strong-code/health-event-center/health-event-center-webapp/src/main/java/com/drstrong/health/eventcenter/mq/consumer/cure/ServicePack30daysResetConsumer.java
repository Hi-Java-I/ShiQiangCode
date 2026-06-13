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
 * 服务30天增加服务剩余次数
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/1
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "cure", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${cure.service.pack.30days.reset.topic}", consumerGroup = "${cure.service.pack.30days.reset.group}")
public class ServicePack30daysResetConsumer implements RocketMQListener<ServicePackMqMsg> {

    @Autowired
    private CureFeignClient cureFeignClient;

    @Override
    public void onMessage(ServicePackMqMsg msg) {
        log.info("【{}】---【cure服务】---【服务30天增加服务剩余次数】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        cureFeignClient.servicePack30daysReset(msg);
        log.info("【{}】---【服务30天增加服务剩余次数】---消费成功", msg.getMessageId());
    }
}
