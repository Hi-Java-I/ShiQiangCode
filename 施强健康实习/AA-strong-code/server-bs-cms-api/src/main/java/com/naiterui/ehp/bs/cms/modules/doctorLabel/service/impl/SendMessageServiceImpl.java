package com.naiterui.ehp.bs.cms.modules.doctorLabel.service.impl;

import com.drstrong.health.common.mq.BaseMessage;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.service.SendMessageService;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class SendMessageServiceImpl implements SendMessageService {
    @Autowired
    private RocketMQTemplate rocketMQTemplate;

    /**
     * 系统报警 - topic
     */
//    public final String TOPID_MESSAGE_SYSTEM_ALARM = "topId_message_system_alarm";
    @Value("${health.cms.rocketmq.topic.message-system-alarm-topic}")
    private String messageSystemAlarmTopic;

    /**
     * 系统报警 - 定时任务tag
     */
    public final String TAGID_MESSAGE_SYSTEM_ALARM_CRON = "tagId_message_system_alarm_cron";

    public final String message_template = "{task}*{labelName}*{time}*{exception}*1";

    @Override
    public void send(String labelName, String errorMessage) {
        BaseMessage baseMessage = new BaseMessage();
        baseMessage.setContent(buildMessageTemplate(labelName, errorMessage));
//        rocketMQTemplate.convertAndSend(TOPID_MESSAGE_SYSTEM_ALARM+ ":" + TAGID_MESSAGE_SYSTEM_ALARM_CRON, baseMessage);
        rocketMQTemplate.convertAndSend(messageSystemAlarmTopic + ":" + TAGID_MESSAGE_SYSTEM_ALARM_CRON, baseMessage);
    }

    private String buildMessageTemplate(String labelName, String errorMessage){
        if(StringUtils.isBlank(labelName)){
            labelName = "labelName";
        }
        if(StringUtils.isBlank(errorMessage)){
            errorMessage = "errorMessage";
        }
        if(errorMessage.length() > 1000){
            errorMessage = errorMessage.substring(0,1000);
        }
        String message = message_template.replace("{task}","医生标签定时任务")
                .replace("{labelName}",labelName)
                .replace("{time}",DateFormatUtils.format(new Date(), "yyyy-MM-dd HH:mm:ss"))
                .replace("{exception}",errorMessage);
        return message;
    }
}
