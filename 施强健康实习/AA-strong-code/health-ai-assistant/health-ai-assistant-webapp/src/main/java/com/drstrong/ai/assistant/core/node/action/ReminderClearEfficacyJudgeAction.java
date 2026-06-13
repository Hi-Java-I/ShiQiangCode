package com.drstrong.ai.assistant.core.node.action;

import cn.hutool.core.util.RandomUtil;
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
 * @date 2025/10/17 16:37
 * @description: 复诊提醒疗效情况识别
 */
@Component(value = NodeConstant.REMINDER_CLEAR_EFFICACY_JUDGE_NODE)
@Slf4j
public class ReminderClearEfficacyJudgeAction extends AbstractNodeAction{

    public static final String REMINDER_CLEAR_EFFICACY_JUDGE_PROMPT_TEMPLATE_UNICODE = "reminderClearEfficacy";
    private final AiPromptTemplateMapper aiPromptTemplateMapper;

    public ReminderClearEfficacyJudgeAction(AiPromptTemplateMapper aiPromptTemplateMapper,
                                            @Qualifier(ChatModelConstant.STRONG_7B_CHAT_MODEL) AbstractChatModel chatModel) {
        this.aiPromptTemplateMapper = aiPromptTemplateMapper;
        this.chatModel = chatModel;
    }

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Stopwatch stopwatch = Stopwatch.createStarted();
        AiPromptTemplateDO aiPromptTemplateDO = aiPromptTemplateMapper.getByUnicode(REMINDER_CLEAR_EFFICACY_JUDGE_PROMPT_TEMPLATE_UNICODE);
        Flux<ChatResponse> chatResponseFlux = getChatResponseFlux(overAllState, aiPromptTemplateDO, Boolean.FALSE);
        // 判断结果添加入graph上下文
        Map<String,Object> resultMap = new HashMap<>();
        resultMap.put(NodeConstant.REMINDER_CLEAR_EFFICACY_JUDGE_NODE, chatResponseFlux);
        resultMap.put(GraphParamConstant.RESPONSE_PARAM, chatResponseFlux);
        log.info("疗效好坏问题识别耗时: {}", stopwatch.elapsed());
        return resultMap;
    }
}
