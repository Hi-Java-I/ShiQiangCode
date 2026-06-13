package com.drstrong.ai.assistant.core.node.action;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.core.chatmodel.AbstractChatModel;
import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.model.constants.ChatModelConstant;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import com.drstrong.ai.assistant.pojo.DO.AiPromptTemplateDO;
import com.google.common.base.Stopwatch;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * @author zsy
 * @date 2025/11/21 15:42
 * @description 一问一答Rag文档召回
 */
@Component(value= NodeConstant.FOLLOW_UP_RAG_CHUNKS_NODE)
@Slf4j
public class FollowUpRagChunksAction extends AbstractNodeAction{
    public FollowUpRagChunksAction(@Qualifier(ChatModelConstant.STRONG_FOLLOW_UP_CHUNKS_ADB_MODEL) AbstractChatModel chatModel) {
        this.chatModel = chatModel;
    }
    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Stopwatch stopwatch = Stopwatch.createStarted();
        AiPromptTemplateDO aiPromptTemplateDO = new AiPromptTemplateDO().setPromptTemplateContext("{" + GraphParamConstant.QUESTION_PARAM + "}");
        Optional<Chat> chat = overAllState.value(GraphParamConstant.REQUEST_PARAM, Chat.class);
        String oldUserContent = chat.map(Chat::getUserContent).orElse(null);
        chat.map(item -> item.setUserContent(overAllState.value(GraphParamConstant.QUESTION_PARAM, String.class).get()));
        Flux<ChatResponse> chatResponseFlux = getChatResponseFlux(overAllState, aiPromptTemplateDO, Boolean.FALSE);
        Map<String, Object> resultMap = new HashMap<>();
        // rag后，改回chat
        chat.map(item -> item.setUserContent(oldUserContent));
        resultMap.put(GraphParamConstant.RESPONSE_PARAM, chatResponseFlux);
        log.info("rag文档召回耗时：{}", stopwatch.elapsed());
        return resultMap;
    }
}
