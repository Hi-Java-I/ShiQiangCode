package com.drstrong.ai.assistant.core.node.action;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.core.chatmodel.AbstractChatModel;
import com.drstrong.ai.assistant.mapper.AiKeyWordMapper;
import com.drstrong.ai.assistant.mapper.AiPromptTemplateMapper;
import com.drstrong.ai.assistant.model.constants.ChatModelConstant;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import com.drstrong.ai.assistant.model.enums.KeyWordTypeEnum;
import com.drstrong.ai.assistant.pojo.DO.AiKeyWordDO;
import com.drstrong.ai.assistant.pojo.DO.AiPromptTemplateDO;
import com.google.common.base.Stopwatch;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author chuangyin
 * @date 2025/10/18 10:15
 * @description: 复诊提醒，引导疗效
 */
@Component(value= NodeConstant.REMINDER_GUIDE_EFFICACY_NODE)
@Slf4j
public class ReminderGuideEfficacyAction extends AbstractNodeAction{
    public static final String REMINDER_GUIDE_EFFICACY_PROMPT_TEMPLATE_UNICODE = "reminderGuideEfficacy";
    private final AiPromptTemplateMapper aiPromptTemplateMapper;
    private final AiKeyWordMapper aiKeyWordMapper;

    public ReminderGuideEfficacyAction(AiPromptTemplateMapper aiPromptTemplateMapper, AiKeyWordMapper aiKeyWordMapper, @Qualifier(ChatModelConstant.STRONG_CHAT_MODEL) AbstractChatModel chatModel) {
        this.aiPromptTemplateMapper = aiPromptTemplateMapper;
        this.aiKeyWordMapper = aiKeyWordMapper;
        this.chatModel = chatModel;
    }

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Stopwatch stopwatch = Stopwatch.createStarted();
        List<AiKeyWordDO> aiKeyWordDOS = aiKeyWordMapper.selectByKeyWordType(KeyWordTypeEnum.KNOWLEDGE_BASE.getType());
        String knowledgeBase = aiKeyWordDOS.stream().map(AiKeyWordDO::getKeyWord).collect(Collectors.joining("。\n"));
        overAllState.input(Map.of(GraphParamConstant.KNOWLEDGE_BASE, knowledgeBase));
        AiPromptTemplateDO aiPromptTemplateDO = aiPromptTemplateMapper.getByUnicode(REMINDER_GUIDE_EFFICACY_PROMPT_TEMPLATE_UNICODE);
        Flux<ChatResponse> chatResponseFlux = getChatResponseFlux(overAllState, aiPromptTemplateDO, Boolean.TRUE);
        Map<String,Object> resultMap = new HashMap<>();
        resultMap.put(NodeConstant.REMINDER_EFFICACY_JUDGE_NODE, chatResponseFlux);
        resultMap.put(GraphParamConstant.RESPONSE_PARAM, chatResponseFlux);
        log.info("引导疗效Action耗时：{}", stopwatch.elapsed());
        return resultMap;
    }
}
