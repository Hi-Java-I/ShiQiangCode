package com.drstrong.health.order.mq;

import com.drstrong.health.common.vo.cure.SyncCureOrderRequest;
import com.drstrong.health.order.config.MqTopicConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/1/15 14:38
 */
@Slf4j
@Service
public class GenerateCureOrderHandler extends BaseMqMessageHandler {

    @Resource
    private MqTopicConfig mqTopicConfig;

    public void generateCureOrder(SyncCureOrderRequest syncCureOrderRequest) {
        if (null == syncCureOrderRequest) {
            log.info("GenerateCureOrderHandler generateCureOrder syncCureOrderRequest is blank");
            return;
        }
        this.sendMsg(mqTopicConfig.getGenerateCureRecordTopic(), mqTopicConfig.getGenerateCureRecordTag(), syncCureOrderRequest);
    }
}
