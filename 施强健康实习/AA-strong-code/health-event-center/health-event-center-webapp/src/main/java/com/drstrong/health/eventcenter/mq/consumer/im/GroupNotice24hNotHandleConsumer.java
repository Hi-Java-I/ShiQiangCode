package com.drstrong.health.eventcenter.mq.consumer.im;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.NoticeMqMsg;
import com.drstrong.health.eventcenter.feign.im.ImFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 通知超过24小时未处理，自动更新为【超时】
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/2
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "im", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${im.admin.24h.no.handle.notice.topic}", consumerGroup = "${im.admin.24h.no.handle.notice.group}")
public class GroupNotice24hNotHandleConsumer implements RocketMQListener<NoticeMqMsg> {

    @Autowired
    private ImFeignClient imFeignClient;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onMessage(NoticeMqMsg message) {
        log.info("【{}】---【im服务】---【通知超过24小时未处理，自动更新为超时】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        imFeignClient.groupNotice24hNotHandle(message);
        log.info("【{}】---【通知超过24小时未处理，自动更新为超时】---消费成功", message.getMessageId());
    }
}
