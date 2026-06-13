package com.drstrong.ai.assistant.core.node.action;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.core.chatmodel.AbstractChatModel;
import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.mapper.AiPromptTemplateMapper;
import com.drstrong.ai.assistant.model.constants.ChatModelConstant;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.GraphResultConstant;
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
 * rag文档召回action
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:12 2025/7/8
 * @description ：rag文档召回action
 */
@Component(value = NodeConstant.RAG_CHUNKS_NODE)
@Slf4j
public class RagChunksAction extends AbstractNodeAction {

    public RagChunksAction(@Qualifier(ChatModelConstant.STRONG_CHUNK_ADB_MODEL) AbstractChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Stopwatch stopwatch = Stopwatch.createStarted();
        AiPromptTemplateDO aiPromptTemplateDO = new AiPromptTemplateDO().setPromptTemplateContext("{" + GraphParamConstant.QUESTION_REWRITE_PARAM + "}");
        // rag前，改写chat的问题
        Optional<Chat> chat = overAllState.value(GraphParamConstant.REQUEST_PARAM, Chat.class);
        String oldUserContent = chat.map(Chat::getUserContent).orElse(null);
        chat.map(item -> item.setUserContent(overAllState.value(GraphParamConstant.QUESTION_REWRITE_PARAM, String.class).get()));
        Flux<ChatResponse> chatResponseFlux = getChatResponseFlux(overAllState, aiPromptTemplateDO, Boolean.FALSE);
        Flux<String> stringFlux = chatResponseFlux.map(chatResponse -> chatResponse.getResult().getOutput().getText());
        String knowledge = stringFlux.reduce((s1, s2) -> s1 + "" + s2).block();
        Map<String,Object> resultMap = new HashMap<>();
        // rag后，改回chat
        chat.map(item -> item.setUserContent(oldUserContent));
        resultMap.put(NodeConstant.RAG_CHUNKS_NODE, chatResponseFlux);
        resultMap.put(GraphParamConstant.KNOWLEDGE_PARAM, knowledge);
        resultMap.put(GraphParamConstant.RESPONSE_PARAM, chatResponseFlux);
        log.info("rag文档召回耗时：{}", stopwatch.elapsed());
        return resultMap;
    }
}
