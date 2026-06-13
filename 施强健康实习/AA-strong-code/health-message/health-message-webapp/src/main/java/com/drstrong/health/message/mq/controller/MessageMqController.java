package com.drstrong.health.message.mq.controller;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.mq.ImMsgAiMqMsg;
import com.drstrong.health.common.mq.MessageAIChatRecordEventMqMsg;
import com.drstrong.health.message.mq.service.MessageMqService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 事件中心回调Controller
 *
 * @author gujiadi@cnstrong.cn
 * @since 2022/7/29
 */
@Slf4j
@RestController
@RequestMapping("/inner/mq/message")
public class MessageMqController {

    @Autowired
    private MessageMqService messageMqService;

    @PostMapping(value = "/systemAlarmTextMsg")
    public Result<Void> systemAlarmTextMsg(@RequestBody BaseMessage message) {
        log.info("【{}】---【事件中心回调】---【系统告警（文本消息）】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        messageMqService.systemAlarmTextMsg(message);
        return Result.success();
    }

    /**
     * 系统告警（定时任务）
     */
    @PostMapping(value = "/systemAlarmCron")
    public void systemAlarmCron(@RequestBody BaseMessage message) {
        log.info("【{}】---【事件中心回调】---【系统告警（定时任务）】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        messageMqService.systemAlarmCron(message);
    }

    /**
     * 全病程业务告警（定时任务）
     */
    @PostMapping(value = "/wholeProcessAlarm")
    public void wholeProcessAlarm(@RequestBody BaseMessage message) {
        log.info("【{}】---【全病程业务告警】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        messageMqService.wholeProcessAlarm(message);
    }

    /**
     * 订单推送失败报警（定时任务）
     */
    @PostMapping(value = "/orderSend")
    public void orderSend(@RequestBody BaseMessage message) {
        log.info("【{}】---【事件中心回调】---【订单推送失败报警（定时任务）】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        messageMqService.orderSend(message);
    }

    /**
     * 短信(延迟发送)
     */
    @PostMapping(value = "/smsDelay")
    public void smsDelay(@RequestBody BaseMessage message) {
        log.info("【{}】---【事件中心回调】---【短信(延迟发送)】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        messageMqService.smsDelay(message);
    }

    /**
     * 短信发送
     */
    @PostMapping(value = "/smsSend")
    public void smsSend(@RequestBody BaseMessage message) {
        log.info("【{}】---【事件中心回调】---【短信发送】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        messageMqService.smsSend(message);
    }

    /**
     * 订阅消息
     */
    @PostMapping(value = "/subscribeSend")
    public void subscribeSend(@RequestBody BaseMessage message) {
        log.info("【{}】---【事件中心回调】---【订阅消息】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        messageMqService.subscribeSend(message);
    }


    /**
     * im消息AI标识
     */
    @PostMapping(value = "/imMsgAssistantAi")
    public void imMsgAssistantAi(@RequestBody ImMsgAiMqMsg message) {
        log.info("【{}】---【事件中心回调】---【im消息AI标识】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        messageMqService.imMsgAssistantAi(message);
    }


    /**
     * im消息埋点
     */
    @PostMapping(value = "/aiMsgBurialPoint")
    public void aiMsgBurialPoint(@RequestBody MessageAIChatRecordEventMqMsg message) {
        log.info("【{}】---【事件中心回调】---【im消息埋点】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        messageMqService.aiMsgBurialPointEvent(message);
    }


}
