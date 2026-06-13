package com.drstrong.ai.assistant.core.node.action;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.core.chatmodel.AbstractChatModel;
import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.mapper.AiPromptTemplateMapper;
import com.drstrong.ai.assistant.model.constants.ChatModelConstant;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import com.drstrong.ai.assistant.pojo.DO.AiPromptTemplateDO;
import com.google.common.base.Stopwatch;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.Map;

/**
 * 大模型法官action
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:13 2025/7/5
 * @description ：大模型法官action
 */
@Component(value = NodeConstant.LLM_JUSTICE_NODE)
@Slf4j
public class LlmJusticeAction extends AbstractNodeAction{
    public static final String LLM_JUSTICE_PROMPT_TEMPLATE_UNICODE = "LlmJustice";

    private final AiPromptTemplateMapper aiPromptTemplateMapper;

    public LlmJusticeAction(AiPromptTemplateMapper aiPromptTemplateMapper,
                            @Qualifier(ChatModelConstant.STRONG_CHAT_MODEL) AbstractChatModel chatModel) {
        this.aiPromptTemplateMapper = aiPromptTemplateMapper;
        this.chatModel = chatModel;
    }

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Stopwatch stopwatch = Stopwatch.createStarted();
        AiPromptTemplateDO aiPromptTemplateDO = aiPromptTemplateMapper.getByUnicode(LLM_JUSTICE_PROMPT_TEMPLATE_UNICODE);
        Flux<ChatResponse> chatResponseFlux = getChatResponseFlux(overAllState, aiPromptTemplateDO, Boolean.TRUE);
        Map<String,Object> resultMap = new HashMap<>();
        resultMap.put(NodeConstant.LLM_JUSTICE_NODE, chatResponseFlux);
        resultMap.put(GraphParamConstant.RESPONSE_PARAM, chatResponseFlux);
        log.info("LLM法官Action耗时：{}", stopwatch.elapsed());
        return resultMap;
    }
}
