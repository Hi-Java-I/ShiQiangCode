package com.drstrong.health.datasync.mq.consumer;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.datasync.manage.TransitionManage;
import com.drstrong.health.datasync.mq.model.SyncDataMessage;
import com.drstrong.health.datasync.strategy.EhpPaseStrategy;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@RocketMQMessageListener(topic = "${data.sync.rocketmq.producer.topic.dataHttpDelaySync}", consumerGroup = "${data.sync.rocketmq.producer.group.dataHttpDelaySync}")
@Slf4j
public class HaiNanSyncHmConsumer implements RocketMQListener<SyncDataMessage> {


    private static final int SEND_HTTP_TO_HM = 1;
    private static final int NOT_HTTP_TO_HM = 0;

    @Value("${health.data.sync.sendHttpToHM}")
    private Integer isSendHttpToHm;

    @Override
    public void onMessage(SyncDataMessage message) {
        log.info("HaiNanSyncHmConsumer mq begin receive message:{}",message);
        if (message == null) return;
        String tableName = message.getTableName();
        if (StringUtils.isBlank(tableName)){
            log.error("HaiNanSyncHmConsumer 获取表名失败 message:{}",message);
            return;
        }
        TransitionManage transitionManage =  EhpPaseStrategy.getResource(tableName);
        if (transitionManage == null) {
            log.error("HaiNanSyncHmConsumer 该表没有制定对应策略 tableName:{}",tableName);
            return;
        }
        if (Objects.equals(SEND_HTTP_TO_HM,isSendHttpToHm)){
            transitionManage.sendHttpToHm(message);
        }else {
            log.info("HaiNanSyncHmConsumer NOT_HTTP_TO_HM data:{}", JSONObject.toJSONString(message));
        }
        log.info("HaiNanSyncHmConsumer mq end consumer delay sync message success!:{}",message);
    }
}
