package com.drstrong.health.eventcenter.mq.consumer.recommend;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.PrescriptionActionEventTraceMqMsg;
import com.drstrong.health.eventcenter.feign.recommend.RecommendFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 医生开方行为埋点 MQ 消费者
 *
 * @author zhangzhenwu
 * @date 2024/12/05 16:30
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "recommend", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${prescription.action.trace.topic}", consumerGroup = "${prescription.action.trace.group}")
public class PrescriptionActionTraceConsumer implements RocketMQListener<PrescriptionActionEventTraceMqMsg> {

    @Resource
    private RecommendFeignClient recommendFeignClient;

    @Override
    public void onMessage(PrescriptionActionEventTraceMqMsg message) {
        log.info("【{}】---【recommend服务】---【开方行为埋点事件】--- 请求体:{}", message.getMessageId(), JSON.toJSONString(message));
        Result<Void> voidResult = recommendFeignClient.prescriptionActionEventTrace(message);
        if (Objects.isNull(voidResult) || !voidResult.isSuccess()) {
            throw new BusinessException("开方行为埋点事件失败");
        }
        log.info("【{}】---【开方行为埋点】---消费成功", message.getMessageId());
    }
}
