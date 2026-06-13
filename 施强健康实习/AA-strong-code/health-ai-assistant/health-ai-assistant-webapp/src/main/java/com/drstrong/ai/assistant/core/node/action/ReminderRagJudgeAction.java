package com.drstrong.ai.assistant.core.node.action;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.core.chatmodel.AbstractChatModel;
import com.drstrong.ai.assistant.mapper.AiPromptTemplateMapper;
import com.drstrong.ai.assistant.model.constants.ChatModelConstant;
import com.drstrong.ai.assistant.model.constants.EdgeConstant;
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
 * @author chuangyin
 * @date 2025/10/20 14:43
 * @description: 是否需要RAG检索
 */
@Component(value= NodeConstant.REMINDER_RAG_JUDGE_NODE)
@Slf4j
public class ReminderRagJudgeAction extends AbstractNodeAction {
 public static final String REMINDER_RAG_JUDGE_PROMPT_TEMPLATE_UNICODE = "reminderRagJudge";

 private final AiPromptTemplateMapper aiPromptTemplateMapper;

    public ReminderRagJudgeAction(AiPromptTemplateMapper aiPromptTemplateMapper, @Qualifier(ChatModelConstant.STRONG_7B_CHAT_MODEL) AbstractChatModel chatModel) {
     this.aiPromptTemplateMapper = aiPromptTemplateMapper;
     this.chatModel = chatModel;
    }

    @Override
 public Map<String, Object> apply(OverAllState overAllState) throws Exception {
     Stopwatch stopwatch = Stopwatch.createStarted();
     AiPromptTemplateDO aiPromptTemplateDO = aiPromptTemplateMapper.getByUnicode(REMINDER_RAG_JUDGE_PROMPT_TEMPLATE_UNICODE);
     Flux<ChatResponse> chatResponseFlux = getChatResponseFlux(overAllState, aiPromptTemplateDO, Boolean.FALSE);
     Map<String,Object> resultMap = new HashMap<>();
     resultMap.put(NodeConstant.REMINDER_RAG_JUDGE_NODE, chatResponseFlux);
     resultMap.put(GraphParamConstant.RESPONSE_PARAM, chatResponseFlux);
     log.info("rag检索判断Action耗时：{}", stopwatch.elapsed());
     return resultMap;
    }
}
