package com.drstrong.health.third.party.mq;

import com.drstrong.health.common.mq.BacklogMqMsg;
import com.drstrong.health.third.party.mq.handler.MqMessageHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @Author Zan
 * @Create 2025/3/28 16:51
 * @ClassName: ThirdPartyBacklogProducer
 * @Description : 三方待办MQ生产者
 */
@Component
@Slf4j
public class ThirdPartyBacklogProducer {

    @Value("${rocketmq.third.party.backlog.topic}")
    private String thirdPartyBacklogTopic;

    @Value("${rocketmq.third.party.backlog.tag}")
    private String thirdPartyBacklogTag;

    @Value("${rocketmq.generic.backlog.topic}")
    private String genericThirdPartyBacklogTopic;

    @Value("${rocketmq.generic.backlog.tag}")
    private String genericThirdPartyBacklogTag;

    @Resource
    private MqMessageHandler mqMessageHandler;

    public void sendBacklog(BacklogMqMsg backlogMqMsg) {
        log.info("三方回调发送MQ处理医生待办入参, backlogMqMsg:{}",  backlogMqMsg);
        mqMessageHandler.sendMsg(thirdPartyBacklogTopic, thirdPartyBacklogTag, backlogMqMsg);
    }

    public void sendGenericBacklog(BacklogMqMsg backlogMqMsg) {
        log.info("通用方法——发送MQ处理医生待办入参, backlogMqMsg:{}",  backlogMqMsg);
        mqMessageHandler.sendMsg(genericThirdPartyBacklogTopic, genericThirdPartyBacklogTag, backlogMqMsg);
    }
}
