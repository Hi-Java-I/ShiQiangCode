/*
package com.drstrong.health.im.mq.consumer;

import com.drstrong.health.common.constant.MqConstant;
import com.drstrong.health.im.mq.msg.AssistantSwitchMqMsg;
import com.drstrong.health.im.service.IImGroupNoticeService;
import com.drstrong.health.im.service.IImGroupOperateRecordService;
import com.drstrong.health.im.service.IMessageService;
import com.drstrong.health.im.service.mongo.ImGroupMongoService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

*/
/**
 * 通知超过24小时未处理，自动更新为【超时】
 *
 * @author xushaohua
 * @date 2021/11/24 17:41
 *//*

@Component
@RocketMQMessageListener(topic = MqConstant.IM_ASSISTANT_SWITCH_TOPIC, consumerGroup = MqConstant.IM_ASSISTANT_SWITCH_CONSUMER)
@Slf4j
public class AssistantOnOffConsumer implements RocketMQListener<AssistantSwitchMqMsg> {
    @Autowired
    IImGroupNoticeService iImGroupNoticeService;

    @Autowired
    IImGroupOperateRecordService iImGroupOperateRecordService;

    @Autowired
    IMessageService iMessageService;

    @Autowired
    ImGroupMongoService imGroupMongoService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onMessage(AssistantSwitchMqMsg message) {
        log.info("start consume imAssistantSwitchTopic, assistantSwitchMqMsg:[{}]", message);


    }
}
*/
