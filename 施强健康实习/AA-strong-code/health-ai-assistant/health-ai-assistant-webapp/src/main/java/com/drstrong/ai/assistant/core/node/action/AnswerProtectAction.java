package com.drstrong.ai.assistant.core.node.action;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.core.chatmodel.AbstractChatModel;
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

/**
 * 回答安全防护action
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 20:49 2025/7/3
 * @description ：回答安全防护action
 */
@Component(value = NodeConstant.ANSWER_PROTECT_NODE)
@Slf4j
public class AnswerProtectAction extends AbstractNodeAction {

    public static final String ANSWER_PROTECT_PROMPT_TEMPLATE_UNICODE = "answerProtect";
    private final AiPromptTemplateMapper aiPromptTemplateMapper;
    public AnswerProtectAction(AiPromptTemplateMapper aiPromptTemplateMapper,
                           @Qualifier(ChatModelConstant.STRONG_7B_CHAT_MODEL) AbstractChatModel chatModel) {
        this.aiPromptTemplateMapper = aiPromptTemplateMapper;
        this.chatModel = chatModel;
    }

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Stopwatch stopwatch = Stopwatch.createStarted();
        AiPromptTemplateDO aiPromptTemplateDO = aiPromptTemplateMapper.getByUnicode(ANSWER_PROTECT_PROMPT_TEMPLATE_UNICODE);
        // 调整response
        Flux<ChatResponse> chatResponseFlux = getChatResponseFlux(overAllState, aiPromptTemplateDO, Boolean.TRUE);
        Map<String,Object> resultMap = new HashMap<>();
        resultMap.put(NodeConstant.ANSWER_PROTECT_NODE, chatResponseFlux);
        resultMap.put(GraphParamConstant.RESPONSE_PARAM, chatResponseFlux);
        log.info(" AnswerProtectAction耗时：{}", stopwatch.elapsed());
        return resultMap;
    }
}
