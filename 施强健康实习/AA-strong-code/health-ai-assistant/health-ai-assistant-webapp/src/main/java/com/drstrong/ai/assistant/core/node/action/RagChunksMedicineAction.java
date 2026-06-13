package com.drstrong.ai.assistant.core.node.action;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.core.chatmodel.AbstractChatModel;
import com.drstrong.ai.assistant.mapper.AiPromptTemplateMapper;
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

/**
 * @Author Zan
 * @Create 2025/11/24 10:51
 * @ClassName: MedicineKnowledgeRagAction
 * @Description : rag文档召回action（药品知识库）
 */
@Component(value = NodeConstant.RAG_CHUNKS_MEDICINE_NODE)
@Slf4j
public class RagChunksMedicineAction extends AbstractNodeAction {

    public static final String RAG_CHUNKS_MEDICINE_NODE = "ragChunksMedicine";

    private final AiPromptTemplateMapper aiPromptTemplateMapper;

    public RagChunksMedicineAction(AiPromptTemplateMapper aiPromptTemplateMapper,
                                   @Qualifier(ChatModelConstant.STRONG_CHUNK_MEDICINE_MODEL) AbstractChatModel chatModel) {
        this.aiPromptTemplateMapper = aiPromptTemplateMapper;
        this.chatModel = chatModel;
    }

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Stopwatch stopwatch = Stopwatch.createStarted();
        AiPromptTemplateDO aiPromptTemplateDO = aiPromptTemplateMapper.getByUnicode(RAG_CHUNKS_MEDICINE_NODE);
        Flux<ChatResponse> chatResponseFlux = getChatResponseFlux(overAllState, aiPromptTemplateDO, Boolean.FALSE);
        Flux<String> stringFlux = chatResponseFlux.map(chatResponse -> chatResponse.getResult().getOutput().getText());
        String knowledge = stringFlux.reduce((s1, s2) -> s1 + "" + s2).block();
        Map<String,Object> resultMap = new HashMap<>();
        resultMap.put(NodeConstant.RAG_CHUNKS_MEDICINE_NODE, chatResponseFlux);
        resultMap.put(GraphParamConstant.MEDICINE_KNOWLEDGE_PARAM, knowledge);
        log.info("rag（药品知识库）检索判断Action耗时：{}", stopwatch.elapsed());
        return resultMap;
    }
}
