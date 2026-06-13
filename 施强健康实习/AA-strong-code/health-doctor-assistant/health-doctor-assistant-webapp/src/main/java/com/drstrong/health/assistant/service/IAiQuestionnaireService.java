package com.drstrong.health.assistant.service;


import com.drstrong.health.assistant.model.request.PushAIToolToDoRequest;

import java.util.List;

public interface IAiQuestionnaireService {

    @Deprecated
    void batchPushAiQuestionnaire(List<String> erpIds);

    void batchPushAiQuestionnaireV2(PushAIToolToDoRequest request);

    void completeToDo(String tempWorkOrderId);
}
