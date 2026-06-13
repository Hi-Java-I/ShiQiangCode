package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.BacklogMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @Author Zan
 * @Create 2025/3/28 17:16
 * @ClassName: ThirdPartyCallbackBacklogConsumer
 * @Description : 三方回调添加待办消费
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${third.party.callback.backlog.topic}", consumerGroup = "${third.party.callback.backlog.group}")
public class ThirdPartyCallbackBacklogConsumer implements RocketMQListener<BacklogMqMsg> {

    @Resource
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(BacklogMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【三方回调添加医生待办】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantFeignClient.backlogThirdPartyByHealthTask(message);
        log.info("【{}】---【三方回调添加医生待办】---消费成功", message.getMessageId());
    }
}
