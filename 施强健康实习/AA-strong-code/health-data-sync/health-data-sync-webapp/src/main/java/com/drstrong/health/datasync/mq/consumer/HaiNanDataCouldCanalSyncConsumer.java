package com.drstrong.health.datasync.mq.consumer;

import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.datasync.manage.TransitionManage;
import com.drstrong.health.datasync.mq.model.CloudCanalMqBaseModel;
import com.drstrong.health.datasync.strategy.EhpPaseStrategy;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;

@Component
@RocketMQMessageListener(topic = "${data.sync.rocketmq.producer.topic.dataSync}", consumerGroup = "${data.sync.rocketmq.producer.group.dataSync}")
@Slf4j
public class HaiNanDataCouldCanalSyncConsumer implements RocketMQListener<CloudCanalMqBaseModel> {
    @Override
    public void onMessage(CloudCanalMqBaseModel message) {
        log.info("HaiNanDataCouldCanalSyncConsumer mq begin received message={}", message);
        if (message == null) return;
        String tableName = message.getTable();
        if (StringUtils.isBlank(tableName)) {
            log.error("HaiNanDataCouldCanalSyncConsumer 获取表名失败 message:{}", message);
            return;
        }
        TransitionManage transitionManage = EhpPaseStrategy.getResource(tableName);
        if (transitionManage == null) {
            log.error("HaiNanDataCouldCanalSyncConsumer 该表没有制定对应策略 tableName:{}", tableName);
            return;
        }
        List dataList = transitionManage.getHaiNanData(message);
        if (CollectionUtils.isEmpty(dataList)) return;
        log.info("HaiNanDataCouldCanalSyncConsumer consumer canal sync message:{}", message);
        Assert.isTrue(transitionManage.syncDataByList(dataList), () -> new BusinessException("数据同步失败" + JSONObject.toJSONString(message)));
        log.info("HaiNanDataCouldCanalSyncConsumer mq end  consumer canal sync message success!:{}", message);
    }
}
