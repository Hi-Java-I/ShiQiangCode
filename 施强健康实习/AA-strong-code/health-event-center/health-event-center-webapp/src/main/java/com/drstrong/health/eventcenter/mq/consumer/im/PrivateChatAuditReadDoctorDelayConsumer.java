package com.drstrong.health.eventcenter.mq.consumer.im;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.AuditReadMsg;
import com.drstrong.health.common.request.CreateDoctorRegisterOrderRequest;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import com.drstrong.health.eventcenter.feign.im.ImFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * @author Gao Linhua
 * @since 2024/7/16
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "im", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${consumer.private-chat.audit-Read.doctor.topic}",
        selectorExpression = "${consumer.private-chat.audit-Read.doctor.tag}",
        consumerGroup = "${consumer.private-chat.audit-Read.doctor.group}")
public class PrivateChatAuditReadDoctorDelayConsumer implements RocketMQListener<AuditReadMsg> {
    @Resource
    private ImFeignClient imFeignClient;

    @Override
    public void onMessage(AuditReadMsg message) {
        log.info("【{}】---【im服务】---【审核通过医生阅读话术】---请求体：{}",message.getMessageId(), JSON.toJSONString(message));
        imFeignClient.hasReadOrSendAgain(message);
        log.info("【{}】---【审核通过医生阅读话术】---消费成功",message.getMessageId());
    }

}
