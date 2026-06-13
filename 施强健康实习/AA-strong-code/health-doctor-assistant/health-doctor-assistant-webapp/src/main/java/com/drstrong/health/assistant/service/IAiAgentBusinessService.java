package com.drstrong.health.assistant.service;

import com.drstrong.health.common.request.ai.AiSceneRequest;

import java.util.List;

public interface IAiAgentBusinessService {

    /**
     * 转人工
     *
     * @param request
     */
    void toArtificial(AiSceneRequest request);


    Boolean getChatSummaryNavigationStatus(String  chatSummaryId);


}
