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
 * @author chuangyin
 * @date 2025/10/21 14:10
 * @description: 判断是否续方
 */

@Component(value = NodeConstant.REMINDER_REQUIRE_PRESCRIPTION_NODE)
@Slf4j
public class ReminderRequirePrescriptionAction extends AbstractNodeAction{
    public static final String REMINDER_REQUIRE_PRESCRIPTION_PROMPT_TEMPLATE_UNICODE = "reminderRequirePrescription";

    private final AiPromptTemplateMapper aiPromptTemplateMapper;


    public ReminderRequirePrescriptionAction(@Qualifier(ChatModelConstant.STRONG_7B_CHAT_MODEL) AbstractChatModel chatModel, AiPromptTemplateMapper aiPromptTemplateMapper) {
        this.chatModel = chatModel;
        this.aiPromptTemplateMapper = aiPromptTemplateMapper;
    }


    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Stopwatch stopwatch = Stopwatch.createStarted();
        AiPromptTemplateDO aiPromptTemplateDO = aiPromptTemplateMapper.getByUnicode(REMINDER_REQUIRE_PRESCRIPTION_PROMPT_TEMPLATE_UNICODE);
        Flux<ChatResponse> chatResponseFlux = getChatResponseFlux(overAllState, aiPromptTemplateDO, Boolean.FALSE);
        // 判断结果添加入graph上下文
        Map<String,Object> resultMap = new HashMap<>();
        resultMap.put(NodeConstant.REMINDER_REQUIRE_PRESCRIPTION_NODE, chatResponseFlux);
        resultMap.put(GraphParamConstant.RESPONSE_PARAM, chatResponseFlux);
        log.info("问题识别耗时: {}", stopwatch.elapsed());
        return resultMap;
    }
}
