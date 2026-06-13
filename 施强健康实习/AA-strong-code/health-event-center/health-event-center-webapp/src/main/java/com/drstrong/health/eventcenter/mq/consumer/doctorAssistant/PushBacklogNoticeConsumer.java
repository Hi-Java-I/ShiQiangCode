package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.MsgReadNotifyDelayMqMsg;
import com.drstrong.health.common.mq.PushBacklogNoticeMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author huangpeng
 * @description 处理待办个推通知
 * @since 2024/7/11
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.push.backlog.notice.topic}", consumerGroup = "${doctor.assistant.push.backlog.notice.group}")
public class PushBacklogNoticeConsumer implements RocketMQListener<PushBacklogNoticeMqMsg> {

    @Resource
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(PushBacklogNoticeMqMsg pushBacklogNoticeMqMsg) {
        try {
            log.info("【{}】---【处理待办个推通知】---请求体：{}", pushBacklogNoticeMqMsg.getMessageId(), JSON.toJSONString(pushBacklogNoticeMqMsg));
            doctorAssistantFeignClient.dealPushBacklogNoticeMq(pushBacklogNoticeMqMsg);
            log.info("【{}】---【处理待办个推通知】---消费成功", pushBacklogNoticeMqMsg.getMessageId());
        } catch (Exception e) {
            log.error("invoke doctorAssistantFeignClient dealPushBacklogNoticeMq error", e);
        }
    }
}
