package com.drstrong.ai.assistant.core.node.action;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.core.chatmodel.AbstractChatModel;
import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.model.constants.ChatModelConstant;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import com.drstrong.ai.assistant.model.enums.KnowledgeKeywordEnum;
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
 * @author chuangyin
 * @date 2025/10/25 15:42
 * @description 私聊Rag文档召回
 */
@Component(value= NodeConstant.PATIENT_PRIVATE_RAG_CHUNKS_NODE)
@Slf4j
public class PatientPrivateRagChunksAction extends AbstractNodeAction{
    public PatientPrivateRagChunksAction(@Qualifier(ChatModelConstant.STRONG_FOLLOW_UP_CHUNKS_ADB_MODEL) AbstractChatModel chatModel) {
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
        // 替换知识库中的关键词为标签
        knowledge = KnowledgeKeywordEnum.replaceCodeWithDesc(knowledge);
        Map<String,Object> resultMap = new HashMap<>();
        // rag后，改回chat
        chat.map(item -> item.setUserContent(oldUserContent));
        resultMap.put(NodeConstant.PATIENT_PRIVATE_RAG_CHUNKS_NODE, chatResponseFlux);
        resultMap.put(GraphParamConstant.KNOWLEDGE_PARAM, knowledge);
        resultMap.put(GraphParamConstant.RESPONSE_PARAM, chatResponseFlux);
        log.info("rag文档召回耗时：{}", stopwatch.elapsed());
        return resultMap;
    }
}
