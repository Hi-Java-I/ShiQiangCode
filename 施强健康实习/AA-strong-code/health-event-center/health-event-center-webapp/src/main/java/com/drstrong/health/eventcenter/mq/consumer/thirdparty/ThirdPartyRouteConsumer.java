package com.drstrong.health.eventcenter.mq.consumer.thirdparty;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.thirdparty.ThirdPartyFeignClient;
import com.drstrong.health.third.party.model.route.mq.ThirdPartyMappingMqMsg;
import com.drstrong.health.third.party.model.route.request.RouteMappingRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "third-party", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${third-party.mapping.topic}", consumerGroup = "${third-party.mapping.group}")
public class ThirdPartyRouteConsumer implements RocketMQListener<ThirdPartyMappingMqMsg> {

    @Autowired
    private ThirdPartyFeignClient thirdPartyFeignClient;

    @Override
    public void onMessage(ThirdPartyMappingMqMsg message) {
        log.info("【{}】---【ThirdParty服务】---【添加路由映射关系】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        RouteMappingRequest request = new RouteMappingRequest();
        BeanUtils.copyProperties(message, request);
        thirdPartyFeignClient.recordMapping(request);
        log.info("【{}】---【添加路由映射关系】---消费成功", message.getMessageId());
    }
}
