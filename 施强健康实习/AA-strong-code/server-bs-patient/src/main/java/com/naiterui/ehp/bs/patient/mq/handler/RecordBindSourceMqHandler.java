package com.naiterui.ehp.bs.patient.mq.handler;

import com.drstrong.health.common.mq.RecordBindSourceMqMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class RecordBindSourceMqHandler {

    @Value("${bs.patient.rocketmq.topic.record-bind-source}")
    private String recordBindSourceTopic;

    @Autowired
    MqMessageHandler mqMessageHandler;


    public void recordBindSourceTopic(RecordBindSourceMqMsg msg) {
        log.info("发送MQ记录绑定来源msg：{}", msg);
        mqMessageHandler.sendMsg(recordBindSourceTopic, null, msg);
    }

}
