package com.drstrong.health.assistant.strategy.ai.chatSummery;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.model.request.ai.chatSummary.AiChatSummeryCreateReq;

/**
 * @Author: xck
 * @Date: 2025/10/14 9:29
 */
public interface IAiChatSummeryStrategy {

    /**
     * 处理并创建 chat summary，返回 chatSummaryId（若不创建返回 null/empty）
     */
    String createChatSummary(AiChatSummeryCreateReq req);
}
