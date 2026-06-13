package com.drstrong.health.assistant.service;


import com.drstrong.health.assistant.model.request.PushAIToolToDoRequest;

import java.util.List;

public interface IAiToDoService {

    /**
     * 推送AI工具待办
     *
     * @param erpIds
     */
    void batchPushAiChatToolTodo(List<String> erpIds);

    /**
     * 完成AI工具待办
     *
     * @param tempBusinessId
     */
    void completeAiChatToolToDo(String tempBusinessId);

}
