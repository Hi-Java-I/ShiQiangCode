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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.Map;

@Component(value= NodeConstant.REMINDER_QUESTION_JUDGE_NODE)
@Slf4j
public class ReminderQuestionJudgeAction extends AbstractNodeAction {
    public static final String REMINDER_QUERY_JUDGE_PROMPT_TEMPLATE_UNICODE = "reminderQuestionJudge";

    private final AiPromptTemplateMapper aiPromptTemplateMapper;

    public ReminderQuestionJudgeAction(@Qualifier(ChatModelConstant.STRONG_7B_CHAT_MODEL) AbstractChatModel chatModel,
                                       AiPromptTemplateMapper aiPromptTemplateMapper) {
        this.chatModel = chatModel;
        this.aiPromptTemplateMapper = aiPromptTemplateMapper;
    }

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Stopwatch stopwatch = Stopwatch.createStarted();
        AiPromptTemplateDO aiPromptTemplateDO = aiPromptTemplateMapper.getByUnicode(REMINDER_QUERY_JUDGE_PROMPT_TEMPLATE_UNICODE);
        Flux<ChatResponse> chatResponseFlux = getChatResponseFlux(overAllState, aiPromptTemplateDO, Boolean.FALSE);
        Map<String,Object> resultMap = new HashMap<>();
        resultMap.put(NodeConstant.REMINDER_QUESTION_JUDGE_NODE, chatResponseFlux);
        resultMap.put(GraphParamConstant.RESPONSE_PARAM, chatResponseFlux);
        log.info("是否无关话题问题识别耗时: {}", stopwatch.elapsed());
        return resultMap;
    }
}
