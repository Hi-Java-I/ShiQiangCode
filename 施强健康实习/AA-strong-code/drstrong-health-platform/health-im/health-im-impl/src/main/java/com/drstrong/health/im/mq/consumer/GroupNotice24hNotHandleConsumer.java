/*
package com.drstrong.health.im.mq.consumer;

import com.drstrong.health.common.mq.NoticeMqMsg;
import com.drstrong.health.im.mq.service.ImMqService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

*/
/**
 * 通知超过24小时未处理，自动更新为【超时】
 *
 * @author lx
 * @date 2021/11/10 16:01
 *//*

@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${health.im.rocketmq.topic.admin-24h-no-handle-notice}",
        consumerGroup = "${health.im.rocketmq.consumer-group.admin-24h-no-handle-notice}")
@Slf4j
public class GroupNotice24hNotHandleConsumer implements RocketMQListener<NoticeMqMsg> {

    @Autowired
    private ImMqService imMqService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onMessage(NoticeMqMsg message) {
        imMqService.groupNotice24hNotHandle(message);
    }
}
*/
