package com.drstrong.health.assistant.strategy.privateChat;


import com.drstrong.health.assistant.model.request.docking.event.ChatEventRequest;
import com.drstrong.health.common.model.Result;

public interface IPrivateChatStrategy {
    /**
     * 生成事件
     * @param request
     * @return
     */
    Result<Void> generateEvent(ChatEventRequest request);
}
