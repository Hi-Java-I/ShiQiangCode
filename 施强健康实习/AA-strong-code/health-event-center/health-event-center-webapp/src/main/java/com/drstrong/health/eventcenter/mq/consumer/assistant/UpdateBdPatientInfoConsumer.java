package com.drstrong.health.eventcenter.mq.consumer.assistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.BdPatientInfoMqMsg;
import com.drstrong.health.eventcenter.feign.assistant.AssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @Author Zan
 * @Create 2025/7/8 17:01
 * @ClassName: UpdateBdPatientInfoConsumer
 * @Description : 患者实名/完善信息同步BD陪诊患者信息
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "assistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${assistant.bd.update.patient.topic}", consumeMode = ConsumeMode.ORDERLY, consumerGroup = "${assistant.bd.update.patient.group}")
public class UpdateBdPatientInfoConsumer implements RocketMQListener<BdPatientInfoMqMsg> {

    @Resource
    private AssistantFeignClient assistantFeignClient;

    @Override
    public void onMessage(BdPatientInfoMqMsg baseMessage) {
        log.info("【{}】---【assistant服务】---【更新BD陪诊患者信息】---请求体：{}", baseMessage.getMessageId(), JSON.toJSONString(baseMessage));
        assistantFeignClient.uploadBdPatientInfo(baseMessage);
    }
}
