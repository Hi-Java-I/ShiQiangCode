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
 * @date 2025/11/19 15:06
 * @description 私聊的补充诊疗记录节点
 */
@Component(value= NodeConstant.PATIENT_PRIVATE_COMPLETE_FOLLOW_UP_NODE)
@Slf4j
public class PatientPrivateCompleteFollowUpAction extends AbstractNodeAction{
    public static final String PATIENT_PRIVATE_COMPLETE_FOLLOW_UP_PROMPT_TEMPLATE_UNICODE = "patientPrivateCompleteFollowUp";

    private final AiPromptTemplateMapper aiPromptTemplateMapper;
    private final AiKeyWordMapper aiKeyWordMapper;

    public PatientPrivateCompleteFollowUpAction(AiPromptTemplateMapper aiPromptTemplateMapper,
                                                AiKeyWordMapper aiKeyWordMapper,
                                                @Qualifier(ChatModelConstant.STRONG_CHAT_MODEL) AbstractChatModel chatModel) {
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
        AiPromptTemplateDO aiPromptTemplateDO = aiPromptTemplateMapper.getByUnicode(PATIENT_PRIVATE_COMPLETE_FOLLOW_UP_PROMPT_TEMPLATE_UNICODE);
        Flux<ChatResponse> chatResponseFlux = getChatResponseFlux(overAllState, aiPromptTemplateDO,Boolean.TRUE);

        Map<String,Object> resultMap = new HashMap<>();
        resultMap.put(NodeConstant.PATIENT_PRIVATE_COMPLETE_FOLLOW_UP_NODE, chatResponseFlux);
        resultMap.put(GraphParamConstant.RESPONSE_PARAM, chatResponseFlux);
        log.info("引导填写下次复诊期action耗时:{}", stopwatch.elapsed());
        return resultMap;
    }
}
