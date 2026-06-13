package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.BacklogMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 处理线下预约挂号的待办相关
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/2
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.backlog.topic}", selectorExpression = "${doctor.assistant.backlog.tag}", consumerGroup = "${doctor.assistant.backlog.group}")
public class BacklogCureReserveConsumer implements RocketMQListener<BacklogMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(BacklogMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【处理线下预约挂号的待办相关】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        Result<Void> result = doctorAssistantFeignClient.backlogCureReserve(message);
        if (!result.isSuccess()) {
            log.error("【{}】---【doctorAssistant服务】---【处理线下预约挂号的待办相关】---消费失败：{}, result={}", message.getMessageId(), JSON.toJSONString(message), result);
            throw new BusinessException(result.getMsg());
        }
        log.info("【{}】---【处理线下预约挂号的待办相关】---消费成功", message.getMessageId());
    }
}
