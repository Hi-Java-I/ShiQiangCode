package com.drstrong.health.eventcenter.mq.consumer.user;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.AgentStatusInquiryMsg;
import com.drstrong.health.common.mq.RecordBindSourceMqMsg;
import com.drstrong.health.eventcenter.feign.user.UserFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 绑定记录
 * @author zkp
 * @date 2022/12/01
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "user", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${user.bind.record.topic}",  consumerGroup = "${user.bind.record.group}")
public class BindRecordConsumer implements RocketMQListener<RecordBindSourceMqMsg> {

    @Autowired
    private UserFeignClient userFeignClient;

    @Override
    public void onMessage(RecordBindSourceMqMsg msg) {
        log.info("【{}】---【user服务】---【绑定记录】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        userFeignClient.bindRecord(msg);
        log.info("【{}】---【绑定记录】---消费成功", msg.getMessageId());
    }
}
