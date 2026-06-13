package com.drstrong.health.message.mq.service;


import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.mq.ImMsgAiMqMsg;
import com.drstrong.health.common.mq.MessageAIChatRecordEventMqMsg;

/**
 * 事件中心回调service层
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/2
 */
public interface MessageMqService {

    /**
     * 系统告警（定时任务）
     */
    void systemAlarmCron(BaseMessage baseMessage);

    /**
     * 订单推送失败报警 （定时任务）
     */
    void orderSend(BaseMessage baseMessage);

    /**
     * 短信(延迟发送)(内部自己调用)
     */
    void smsDelay(BaseMessage baseMessage);

    /**
     * 短信发送
     */
    void smsSend(BaseMessage baseMessage);

    /**
     * 订阅消息
     */
    void subscribeSend(BaseMessage baseMessage);

    /**
     * im消息ai标识处理
     *
     * @param imMsgAiMqMsg
     */
    void imMsgAssistantAi(ImMsgAiMqMsg imMsgAiMqMsg);

    /**
     * AI消息埋点
     * @param aiChatRecordEventMqMsg
     */
    void aiMsgBurialPointEvent(MessageAIChatRecordEventMqMsg aiChatRecordEventMqMsg);

    /**
     * 全病程告警
     * @param message
     */
    void wholeProcessAlarm(BaseMessage message);

    /**
     * 文本消息
     *
     * @author liuqiuyi
     * @date 2025/12/18 9:09
     */
    void systemAlarmTextMsg(BaseMessage message);
}
