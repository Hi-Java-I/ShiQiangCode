package com.drstrong.health.message.mq.service.Impl;


import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.mq.ImMsgAiMqMsg;
import com.drstrong.health.common.mq.MessageAIChatRecordEventMqMsg;
import com.drstrong.health.message.ai.service.AIService;
import com.drstrong.health.message.ai.service.IMessageAIChatRecordEventService;
import com.drstrong.health.message.mq.enums.SystemAlarmTypeEnum;
import com.drstrong.health.message.mq.service.MessageMqService;
import com.drstrong.health.message.service.ISendService;
import com.drstrong.health.message.service.handle.SmsHandler;
import com.drstrong.health.message.service.sms.ISmsService;
import com.drstrong.health.message.service.subscribe.ISubscribeMessageService;
import com.drstrong.health.message.service.subscribe.SubscribeMessageServiceFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/2
 */
@Slf4j
@Service
public class MessageMqServiceImpl implements MessageMqService {

    @Autowired
    private SmsHandler smsHandler;

    @Autowired
    private ISmsService smsService;

    @Autowired
    private AIService aiService;

    @Resource
    private IMessageAIChatRecordEventService aiChatRecordEventService;

    @Resource(name = "systemAlarmEnterpriseWechatSendServiceImpl")
    private ISendService systemAlarmEnterpriseWechatSendServiceImpl;

    @Resource(name = "wholeProcessAlarmEnterpriseWechatSendServiceImpl")
    private ISendService wholeProcessAlarmEnterpriseWechatSendServiceImpl;

    @Override
    public void systemAlarmCron(BaseMessage baseMessage) {
        try {
            log.info("[系统告警]-定时任务告警监听器收到一条消息，message:{}", baseMessage);
            if (null != baseMessage && CharSequenceUtil.isNotEmpty(baseMessage.getContent())) {
                systemAlarmEnterpriseWechatSendServiceImpl.send(SystemAlarmTypeEnum.CRON_JOB.getValue(), baseMessage.getContent());
            } else {
                log.warn("[系统告警]-定时任务告警监听器参数错误，message:{}", baseMessage);
            }
        } catch (Exception e) {
            log.error("[系统告警]-定时任务告警监听器错误，message:{}", baseMessage, e);
        }
    }

    @Override
    public void orderSend(BaseMessage baseMessage) {
        try {
            log.info("[订单推送失败告警]-定时任务告警监听器收到一条消息，message:{}", baseMessage);
            if (null != baseMessage && CharSequenceUtil.isNotEmpty(baseMessage.getContent())) {
                systemAlarmEnterpriseWechatSendServiceImpl.send(SystemAlarmTypeEnum.ORDERSEND_JOB.getValue(), baseMessage.getContent());
            } else {
                log.warn("[订单推送失败告警]-定时任务告警监听器参数错误，message:{}", baseMessage);
            }
        } catch (Exception e) {
            log.error("[订单推送失败告警]-定时任务告警监听器错误，message:{}", baseMessage, e);
        }
    }

    @Override
    public void smsDelay(BaseMessage message) {
        smsHandler.realTimeSMSSending(message.getContent());
    }

    @Override
    public void smsSend(BaseMessage message) {
        try {
            log.info("[短信消息]-短信监听器收到一条消息，message:{}", message);
            if (null != message && CharSequenceUtil.isNotEmpty(message.getContent())) {
                smsService.send(message.getContent());
            } else {
                log.warn("[短信消息]-短信告警监听器参数错误，message:{}", message);
            }
        } catch (Exception e) {
            log.error("[短信消息]-短信告警监听器错误，message:{}", message, e);
        }
    }

    @Override
    public void subscribeSend(BaseMessage message) {
        log.info("订阅消息——消费者消费 message:{}", message);
        try {
            //模板ID:参数:openId
            String[] arr = message.getContent().split(StrUtil.COLON);
            String msgType = arr[0];
            log.info("微信订阅消息推送模板:{}", msgType);
            ISubscribeMessageService subscribeMessageService = SubscribeMessageServiceFactory.getMessage(msgType);
            subscribeMessageService.startProcessSubscribeMessage(arr);
        } catch (Exception e) {
            log.error("微信订阅消息出错 message : {} , error : {}", message, e);
        }
    }

    @Override
    public void imMsgAssistantAi(ImMsgAiMqMsg imMsgAiMqMsg) {
        try {
            aiService.handleImMsgAi(imMsgAiMqMsg);
        } catch (Exception e) {
            log.error("im消息ai展示标识处理异常 message : {} , error : {}", JSONUtil.toJsonStr(imMsgAiMqMsg), e);
        }
    }

    @Override
    public void aiMsgBurialPointEvent(MessageAIChatRecordEventMqMsg aiChatRecordEventMqMsg) {
        try {
            aiChatRecordEventService.aiMsgBurialPointEvent(aiChatRecordEventMqMsg);
        } catch (Exception e) {
            log.error("AI消息埋点异常,message:{},error:{}", JSONUtil.toJsonStr(aiChatRecordEventMqMsg), e);
        }
    }

    @Override
    public void wholeProcessAlarm(BaseMessage baseMessage) {
        try {
            log.info("[全病程告警]-告警监听器收到一条消息，message:{}", baseMessage);
            if (null != baseMessage && CharSequenceUtil.isNotEmpty(baseMessage.getContent())) {
                wholeProcessAlarmEnterpriseWechatSendServiceImpl.send(SystemAlarmTypeEnum.WHOLE_PROCESS.getValue(), baseMessage.getContent());
            } else {
                log.warn("[全病程告警]-定时任务告警监听器参数错误，message:{}", baseMessage);
            }
        } catch (Exception e) {
            log.error("[全病程告警]-定时任务告警监听器错误，message:{}", baseMessage, e);
        }
    }

    /**
     * 文本消息
     *
     * @param baseMessage
     * @author liuqiuyi
     * @date 2025/12/18 9:09
     */
    @Override
    public void systemAlarmTextMsg(BaseMessage baseMessage) {
        try {
            log.info("[系统告警]-告警监听器收到一条消息，message:{}", baseMessage);
            if (null != baseMessage && CharSequenceUtil.isNotEmpty(baseMessage.getContent())) {
                systemAlarmEnterpriseWechatSendServiceImpl.send(SystemAlarmTypeEnum.TEXT_MESSAGE.getValue(), baseMessage.getContent());
            } else {
                log.warn("[系统告警]-告警监听器参数错误，message:{}", baseMessage);
            }
        } catch (Exception e) {
            log.error("[系统告警]-告警监听器错误，message:{}", baseMessage, e);
        }
    }
}
