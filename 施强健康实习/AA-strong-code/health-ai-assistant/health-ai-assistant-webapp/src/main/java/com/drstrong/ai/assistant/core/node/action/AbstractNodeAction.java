package com.drstrong.ai.assistant.core.node.action;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import com.drstrong.ai.assistant.core.chatmodel.AbstractChatModel;
import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.pojo.DO.AiPromptTemplateDO;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import reactor.core.publisher.Flux;

/**
 * nodeAction 抽象类
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 17:50 2025/7/4
 * @description ：nodeAction 抽象类
 */
public abstract class AbstractNodeAction implements NodeAction {
    protected AbstractChatModel chatModel;

    protected Flux<ChatResponse> getChatResponseFlux(OverAllState overAllState, AiPromptTemplateDO aiPromptTemplateDO, Boolean isMemory) {
        SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate(aiPromptTemplateDO.getPromptTemplateContext());
        Message message = systemPromptTemplate.createMessage(overAllState.data());
        return overAllState.value(GraphParamConstant.REQUEST_PARAM, Chat.class)
                .map(chat -> chatModel.streamChat(chat.setIsMemory(isMemory).setSystemContent(message)))
                .orElseThrow(() -> new RuntimeException("请求参数缺失"));
    }

    protected ChatResponse getChatResponse(OverAllState overAllState, AiPromptTemplateDO aiPromptTemplateDO, Boolean isMemory) {
        SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate(aiPromptTemplateDO.getPromptTemplateContext());
        Message message = systemPromptTemplate.createMessage(overAllState.data());
        return overAllState.value(GraphParamConstant.REQUEST_PARAM, Chat.class)
                .map(chat -> chatModel.callChat(chat.setIsMemory(isMemory).setSystemContent(message)))
                .orElseThrow(() -> new RuntimeException("请求参数缺失"));
    }
}

