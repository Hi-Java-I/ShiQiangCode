package com.drstrong.health.eventcenter.mq.consumer.eventtrace;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.eventtrace.BusinessEventRecordMqRemoteApi;
import com.drstrong.health.eventtrace.mq.model.GeneralMessage;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 时间记录消费者
 *
 * @Author ：leonis wu
 * @Date ： Created in 20:39 2024/8/22
 * @Description：时间记录消费者
 * @Modified By：
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "eventtrace", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${eventtrace.business.topic}", consumeMode = ConsumeMode.ORDERLY, consumerGroup = "${eventtrace.business.topic}")
public class BusinessEventConsumer implements RocketMQListener<GeneralMessage> {

    @Autowired
    private BusinessEventRecordMqRemoteApi businessEventRecordMqRemoteApi;

    @Override
    public void onMessage(GeneralMessage generalMessage) {
        log.info("【eventtrave服务】---【事件埋点】--- 请求体：{}", JSON.toJSONString(generalMessage));
        businessEventRecordMqRemoteApi.consumerBusinessEventRecordMsg(generalMessage);
        log.info("【eventtrave服务】---【事件埋点】消费成功,请求体：{}", JSON.toJSONString(generalMessage));
    }
}
