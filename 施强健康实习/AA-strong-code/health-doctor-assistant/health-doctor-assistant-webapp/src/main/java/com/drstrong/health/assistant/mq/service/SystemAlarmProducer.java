package com.drstrong.health.assistant.mq.service;

import cn.hutool.core.date.DateUtil;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.mq.BaseMessage;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/18 16:17
 */
@Component
public class SystemAlarmProducer {
    @Value("${rocketmq.alarm.topic}")
    private String alarmTopic;
    @Value("${rocketmq.alarm.tag}")
    private String alarmTag;

    @Resource
    private RocketMQTemplate rocketMQTemplate;

    public void sendSystemAlarm(String business, String url, String message) {
        sendSystemAlarm(business, url, message, 3);
    }

    public void sendSystemAlarm(String business, String url, String message, Integer retryTimes) {
        BaseMessage baseMessage = new BaseMessage();
        baseMessage.setContent(buildMessage(business, url, message, retryTimes));
        rocketMQTemplate.convertAndSend(alarmTopic + ":" + alarmTag, baseMessage);
    }


    /**
     * 构建消息
     *
     * @param business   业务名称
     * @param url        url
     * @param message    消息
     * @param retryTimes 重试次数
     * @return {@link String}
     */
    private String buildMessage(String business, String url, String message, Integer retryTimes) {
        // 服务名*任务名称*时间*异常信息*重试次数
        return String.format("%s*%s异常,URL:%s*%s*%s*%s", ServiceNameConstants.DOCTOR_ASSISTANT,
                business,
                url,
                DateUtil.now(),
                message,
                retryTimes);
    }
}
