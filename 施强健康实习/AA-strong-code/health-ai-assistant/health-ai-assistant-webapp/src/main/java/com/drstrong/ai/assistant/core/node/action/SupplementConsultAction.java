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
import jakarta.annotation.Resource;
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
 * @author xck
 * @date 2025/11/03 10:19
 * @description 触发问诊action
 */
@Component(value = NodeConstant.SUPPLEMENT_CONSULT_NODE)
@Slf4j
public class SupplementConsultAction extends AbstractNodeAction{

    public static final String SUPPLEMENT_CONSULT = "supplementConsult";
    private final AiPromptTemplateMapper aiPromptTemplateMapper;

    @Resource
    private AiKeyWordMapper aiKeyWordMapper;

    public SupplementConsultAction(AiPromptTemplateMapper aiPromptTemplateMapper,
                                   @Qualifier(ChatModelConstant.STRONG_CHAT_MODEL) AbstractChatModel chatModel) {
        this.aiPromptTemplateMapper = aiPromptTemplateMapper;
        this.chatModel = chatModel;
    }

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Stopwatch stopwatch = Stopwatch.createStarted();
        List<AiKeyWordDO> aiKeyWordDOS = aiKeyWordMapper.selectByKeyWordType(KeyWordTypeEnum.KNOWLEDGE_BASE.getType());
        String knowledgeBase = aiKeyWordDOS.stream().map(AiKeyWordDO::getKeyWord).collect(Collectors.joining("。\n"));
        overAllState.input(Map.of(GraphParamConstant.KNOWLEDGE_BASE, knowledgeBase));
        AiPromptTemplateDO aiPromptTemplateDO = aiPromptTemplateMapper.getByUnicode(SUPPLEMENT_CONSULT);
        Flux<ChatResponse> chatResponseFlux = getChatResponseFlux(overAllState, aiPromptTemplateDO, Boolean.TRUE);
        // 判断结果添加入graph上下文
        Map<String,Object> resultMap = new HashMap<>();
        resultMap.put(NodeConstant.SUPPLEMENT_CONSULT_NODE, chatResponseFlux);
        resultMap.put(GraphParamConstant.RESPONSE_PARAM, chatResponseFlux);
        log.info("填写诊断及复诊日期-触发问诊耗时: {}", stopwatch.elapsed());
        return resultMap;
    }
}
