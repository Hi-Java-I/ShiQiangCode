package com.drstrong.health.eventcenter.mq.consumer.user;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ThirdPartyRegisterMqMsg;
import com.drstrong.health.eventcenter.feign.user.UserFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "user", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${third.party.doctor.register.topic}", consumerGroup = "${third.party.doctor.register.group}")
public class ThirdPartyRegisterConsumer implements RocketMQListener<ThirdPartyRegisterMqMsg> {

    @Resource
    private UserFeignClient userFeignClient;

    @Override
    public void onMessage(ThirdPartyRegisterMqMsg thirdPartyRegisterMqMsg) {
        log.info("【{}】---【user服务】---【注册三方医生】---请求体：{}", thirdPartyRegisterMqMsg.getMessageId(), JSON.toJSONString(thirdPartyRegisterMqMsg));
        userFeignClient.thirdRegister(thirdPartyRegisterMqMsg);
        log.info("【{}】---【注册三方医生】---消费成功", thirdPartyRegisterMqMsg.getMessageId());
    }
}
