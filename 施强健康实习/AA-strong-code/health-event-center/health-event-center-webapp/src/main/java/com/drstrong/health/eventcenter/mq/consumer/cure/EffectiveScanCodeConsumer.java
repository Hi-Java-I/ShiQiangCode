package com.drstrong.health.eventcenter.mq.consumer.cure;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.EffectiveScanCodeCreateCheckMqMsg;
import com.drstrong.health.eventcenter.feign.cure.CureFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "cure", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${cure.effective.scan.code}",
        consumerGroup = "${cure.effective.scan.code.group}")
public class EffectiveScanCodeConsumer implements RocketMQListener<EffectiveScanCodeCreateCheckMqMsg> {

    @Autowired
    private CureFeignClient cureFeignClient;

    @Override
    public void onMessage(EffectiveScanCodeCreateCheckMqMsg message) {
        log.info("【{}】---【cure服务】---【有效扫码工单生成判断】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        cureFeignClient.effectiveScanCode(message);
        log.info("【{}】---【有效扫码工单生成判断】---消费成功", message.getMessageId());
    }

}
