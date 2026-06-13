package com.drstrong.health.eventcenter.mq.consumer.im;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.MonitoringGroupMqMsg;
import com.drstrong.health.eventcenter.feign.im.ImFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author huangpeng
 * @description monitoringGroupMqMsg
 * @since 2024/7/10
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "im", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${im.monitoring.group.msg.topic}", selectorExpression = "${im.monitoring.group.msg.tag}", consumerGroup = "${im.monitoring.group.msg.group}")
public class ImMonitoringGroupMsgConsumer implements RocketMQListener<MonitoringGroupMqMsg> {

    @Resource
    private ImFeignClient imFeignClient;

    @Override
    public void onMessage(MonitoringGroupMqMsg monitoringGroupMqMsg) {
        log.info("【{}】---【im服务】---【延迟监控群聊消息】---请求体：{}", monitoringGroupMqMsg.getMessageId(), JSON.toJSONString(monitoringGroupMqMsg));
        imFeignClient.monitoringGroupMsg(monitoringGroupMqMsg);
        log.info("【{}】---【延迟监控群聊消息】---消费成功", monitoringGroupMqMsg.getMessageId());
    }
}
