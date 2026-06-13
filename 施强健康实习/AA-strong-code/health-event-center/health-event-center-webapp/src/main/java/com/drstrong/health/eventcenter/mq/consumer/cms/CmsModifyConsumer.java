package com.drstrong.health.eventcenter.mq.consumer.cms;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.cms.CmsFeignClient;
import com.drstrong.health.eventcenter.feign.finance.FinanceClient;
import com.drstrong.health.eventtrace.mq.model.GeneralMessage;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;


/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/2/9 14:59
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "cms", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${cms.modify.topic}",
        consumerGroup = "${cms.modify.group}")
public class CmsModifyConsumer implements RocketMQListener<GeneralMessage> {
    @Autowired
    private CmsFeignClient cmsFeignClient;

    @Override
    public void onMessage(GeneralMessage message) {
        log.info("【{}】---【cms服务】---【异步处理换绑】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        cmsFeignClient.adModifyClient(message);
        log.info("【{}】---【cms服务】---【异步处理换绑】---消费成功：{}", message.getMessageId(), JSON.toJSONString(message));
    }
}
