package com.drstrong.health.eventcenter.mq.consumer.cure;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.vo.cure.SyncCureOrderRequest;
import com.drstrong.health.eventcenter.feign.cure.CureFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/1/15 14:26
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "cure", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${cure.consult.generate.record.topic:topId_consult_generate_record}", consumerGroup = "${cure.consult.generate.record.group:gId_consult_generate_record}")
public class GenerateConsultRecordConsumer implements RocketMQListener<SyncCureOrderRequest> {
    @Resource
    private CureFeignClient cureFeignClient;

    @Override
    public void onMessage(SyncCureOrderRequest syncCureOrderRequest) {
        log.info("【{}】---【cure服务】---【同步问诊订单】---请求体：{}", syncCureOrderRequest.getMessageId(), JSON.toJSONString(syncCureOrderRequest));
        cureFeignClient.syncConsultRecord(syncCureOrderRequest);
        log.info("【{}】---【同步问诊订单】---消费成功", syncCureOrderRequest.getMessageId());
    }
}
