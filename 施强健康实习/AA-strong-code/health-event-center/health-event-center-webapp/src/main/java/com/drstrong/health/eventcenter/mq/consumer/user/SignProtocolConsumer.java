package com.drstrong.health.eventcenter.mq.consumer.user;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.AgentStatusInquiryMsg;
import com.drstrong.health.eventcenter.feign.user.UserFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 签署协议
 * @author gujiadi@cnstrong.cn
 * @date 2022/9/23
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "user", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${user.sign.protocol.topic}", selectorExpression = "${user.sign.protocol.tag}", consumerGroup = "${user.sign.protocol.group}", consumeMode = ConsumeMode.ORDERLY)
public class SignProtocolConsumer implements RocketMQListener<AgentStatusInquiryMsg> {

    @Autowired
    private UserFeignClient userFeignClient;

    @Override
    public void onMessage(AgentStatusInquiryMsg msg) {
        log.info("【{}】---【user服务】---【签署协议】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        userFeignClient.signProtocol(msg);
        log.info("【{}】---【签署协议】---消费成功", msg.getMessageId());
    }
}
