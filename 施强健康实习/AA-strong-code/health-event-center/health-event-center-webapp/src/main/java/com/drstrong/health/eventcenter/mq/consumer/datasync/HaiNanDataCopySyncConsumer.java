package com.drstrong.health.eventcenter.mq.consumer.datasync;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.datasync.mq.model.SyncDataMessage;
import com.drstrong.health.eventcenter.feign.datasync.DataSyncFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "dataSync", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${data.sync.rocketmq.dataCopySync.topic}", consumerGroup = "${data.sync.rocketmq.dataCopySync.group}")
@Slf4j
public class HaiNanDataCopySyncConsumer implements RocketMQListener<SyncDataMessage> {

    @Autowired
    private DataSyncFeignClient dataSyncFeignClient;

    @Override
    public void onMessage(SyncDataMessage message) {
        log.info("【{}】---【data-sync】---【消费海南Copy库数据同步Mq】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        dataSyncFeignClient.haiNanDataCopySyncConsumer(message);
        log.info("【{}】---【data-sync】---【消费海南Copy库数据同步Mq】---消费成功", message.getMessageId());
    }

}
