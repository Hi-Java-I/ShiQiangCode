package com.drstrong.health.eventcenter.mq.consumer.recommend;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.PreWaitBuyAiAgentServiceMqMsg;
import com.drstrong.health.eventcenter.feign.recommend.RecommendFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @author zzw
 * @title 处方待购ai智能体服务
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "recommend", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(
        topic = "${health.recommend.prescription.wait.buy.ai.agent.service.topic}",
        consumerGroup = "${health.recommend.prescription.wait.buy.ai.agent.service.group}"
)
public class PreWaitBuyAiAgentServiceConsumer implements RocketMQListener<PreWaitBuyAiAgentServiceMqMsg> {

    @Resource
    private RecommendFeignClient recommendFeignClient;

    @Override
    public void onMessage(PreWaitBuyAiAgentServiceMqMsg preWaitBuyAiAgentServiceMqMsg) {
        log.info("【recommend服务】---【处方待购智能体服务开始】---请求体：{}", JSONUtil.toJsonStr(preWaitBuyAiAgentServiceMqMsg));
        Result<Void> result = recommendFeignClient.startPreWaitBuyAiAgentService(preWaitBuyAiAgentServiceMqMsg);
        if (Objects.isNull(result) || !result.isSuccess()) {
            log.error("【{}】---【处方待购智能体服务开始】---消费失败", preWaitBuyAiAgentServiceMqMsg.getMessageId());
            throw new BusinessException("处方待购智能体服务开始处理失败");
        }
        log.info("【{}】---【处方待购智能体服务开始】---消费成功", preWaitBuyAiAgentServiceMqMsg.getMessageId());
    }
}
