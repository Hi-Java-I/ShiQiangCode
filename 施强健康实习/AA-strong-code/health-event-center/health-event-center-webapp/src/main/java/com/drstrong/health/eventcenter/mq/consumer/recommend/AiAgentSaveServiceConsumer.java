package com.drstrong.health.eventcenter.mq.consumer.recommend;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.AiSaveAgentServiceMqMsg;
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
 * @author xck
 * @title ai智能体服务保存
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "recommend", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(
        topic = "${health.recommend.ai.agent.save.service.topic:topId_ai_save_agent}",
        consumerGroup = "${health.recommend.ai.agent.save.service.group:gId_ai_save_agent}"
)
public class AiAgentSaveServiceConsumer implements RocketMQListener<AiSaveAgentServiceMqMsg> {

    @Resource
    private RecommendFeignClient recommendFeignClient;

    @Override
    public void onMessage(AiSaveAgentServiceMqMsg aiSaveAgentServiceMqMsg) {
        log.info("【recommend服务】---【智能体保存服务开始】---请求体：{}", JSONUtil.toJsonStr(aiSaveAgentServiceMqMsg));
        Result<Void> result = recommendFeignClient.startAiAgentSaveService(aiSaveAgentServiceMqMsg);
        if (Objects.isNull(result) || !result.isSuccess()) {
            log.error("【{}】---【智能体保存服务开始】---消费失败", aiSaveAgentServiceMqMsg.getMessageId());
            throw new BusinessException("智能体保存服务开始处理失败");
        }
        log.info("【{}】---【智能体保存服务开始】---消费成功", aiSaveAgentServiceMqMsg.getMessageId());
    }
}
