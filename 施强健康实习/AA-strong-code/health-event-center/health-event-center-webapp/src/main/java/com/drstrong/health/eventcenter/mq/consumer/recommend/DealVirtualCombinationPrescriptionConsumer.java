package com.drstrong.health.eventcenter.mq.consumer.recommend;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.MedicationRecommendationEsignMqMsg;
import com.drstrong.health.common.mq.VirtualCombinationMqMsg;
import com.drstrong.health.eventcenter.feign.recommend.RecommendFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @Author Zan
 * @Create 2025/8/01 14:44
 * @ClassName: DealVirtualCombinationPrescriptionConsumer
 * @Description : 保存虚拟推荐方消费者
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "recommend", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(
        topic = "${recommend.deal.virtual.combination.prescription.topic}",
        selectorExpression = "${recommend.deal.virtual.combination.prescription.tag}",
        consumerGroup = "${recommend.deal.virtual.combination.prescription.group}"
)
public class DealVirtualCombinationPrescriptionConsumer implements RocketMQListener<VirtualCombinationMqMsg> {

    @Resource
    private RecommendFeignClient recommendFeignClient;

    @Override
    public void onMessage(VirtualCombinationMqMsg virtualCombinationMqMsg) {
        log.info("【{}】---【recommend服务】---【处理(保存)虚拟推荐方】---请求体：{}", virtualCombinationMqMsg.getMessageId(), JSON.toJSONString(virtualCombinationMqMsg));
        Result<Void> result = recommendFeignClient.dealVirtualCombinationPrescription(virtualCombinationMqMsg);
        if (Objects.isNull(result) || !result.isSuccess()) {
            log.error("【{}】---【处理(保存)虚拟推荐方】---消费失败", virtualCombinationMqMsg.getMessageId());
            throw new BusinessException("处理(保存)虚拟推荐方失败");
        }
        log.info("【{}】---【处理(保存)虚拟推荐方】---消费成功", virtualCombinationMqMsg.getMessageId());
    }
}
