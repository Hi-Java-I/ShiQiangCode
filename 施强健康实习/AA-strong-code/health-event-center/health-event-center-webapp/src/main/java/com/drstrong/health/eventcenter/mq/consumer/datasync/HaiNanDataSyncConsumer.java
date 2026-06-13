package com.drstrong.health.eventcenter.mq.consumer.datasync;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.datasync.mq.model.CloudCanalMqBaseModel;
import com.drstrong.health.eventcenter.feign.datasync.DataSyncFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;


@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "dataSync", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${data.sync.rocketmq.dataSync.topic}", consumerGroup = "${data.sync.rocketmq.dataSync.group}")
@Slf4j
public class HaiNanDataSyncConsumer implements RocketMQListener<CloudCanalMqBaseModel> {

    @Autowired
    private DataSyncFeignClient dataSyncFeignClient;

    @Override
    public void onMessage(CloudCanalMqBaseModel message) {
        log.info("【{}】---【data-sync】---【消费海南数据同步canalMq】---请求体：{}", message.getTable(), JSON.toJSONString(message));
        dataSyncFeignClient.haiNanDataCouldCanalSyncConsumer(message);
        log.info("【{}】---【data-sync】---【消费海南数据同步canalMq】---消费成功", message.getTable());
    }
}
