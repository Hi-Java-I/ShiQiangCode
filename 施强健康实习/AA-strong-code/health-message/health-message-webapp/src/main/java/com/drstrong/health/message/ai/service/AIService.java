package com.drstrong.health.message.ai.service;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.ImMsgAiMqMsg;
import com.drstrong.health.message.ai.AIHistoryMsgResponse;
import com.drstrong.health.message.ai.AIHistoryRequest;
import com.drstrong.health.message.ai.AIResultRequest;
import com.drstrong.health.message.ai.AIResultResponse;
import com.drstrong.health.message.ai.dto.AIRequest;
import reactor.core.publisher.Flux;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/6/26
 */
public interface AIService {

    AIResultResponse questionAnswer(AIResultRequest aiResultRequest);

    void saveRequestToMongo(AIRequest aiRequest, String result);

    AIHistoryMsgResponse msgHistory(AIHistoryRequest aiHistoryRequest);

    /**
     * 流式ai问答
     *
     * @return
     */
    Flux<Result<AIResultResponse>> questionStreamAnswer(AIResultRequest aiResultRequest);

    /**
     * im群聊流式ai问答
     *
     * @return
     */
    Flux<Result<AIResultResponse>> groupQuestionStreamAnswer(AIResultRequest aiResultRequest);

    /**
     * 处理im消息ai标识
     * @param imMsgAiMqMsg
     */
    void handleImMsgAi(ImMsgAiMqMsg imMsgAiMqMsg);
}
