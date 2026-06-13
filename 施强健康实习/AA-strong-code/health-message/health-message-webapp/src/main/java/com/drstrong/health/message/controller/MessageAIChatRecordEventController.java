package com.drstrong.health.message.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.message.ai.service.IMessageAIChatRecordEventService;
import com.drstrong.health.message.model.request.MessageAIChatRecordEventRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @since 2024/12/26
 */
@RestController
@RequestMapping("/message/aiChat/record/event")
public class MessageAIChatRecordEventController {

    @Resource
    private IMessageAIChatRecordEventService messageAIChatRecordEventService;

    /**
     * AI消息埋点记录
     */
    @PostMapping("/burialPoint")
    public Result<Void> aiMsgBurialPointMq(@RequestBody MessageAIChatRecordEventRequest request) {
        messageAIChatRecordEventService.aiMsgBurialPointMq(request);
        return Result.success();
    }

}
