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
 * 西药配位禁忌action
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 10:09 2025/8/27
 * @description ：西药配位禁忌action
 */
@Component(value = NodeConstant.MEDICINE_INCOMPATIBILITY_NODE)
@Slf4j
public class MedicineIncompatibilityAction extends AbstractNodeAction {

    public static final String MEDICINE_INCOMPATIBILITY_PROMPT_TEMPLATE_UNICODE = "medicineIncompatibility";
    private final AiPromptTemplateMapper aiPromptTemplateMapper;

    public MedicineIncompatibilityAction(AiPromptTemplateMapper aiPromptTemplateMapper,
                                     @Qualifier(ChatModelConstant.STRONG_RAG_CHAT_MODEL) AbstractChatModel chatModel) {
        this.aiPromptTemplateMapper = aiPromptTemplateMapper;
        this.chatModel = chatModel;
    }

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Stopwatch stopwatch = Stopwatch.createStarted();
        AiPromptTemplateDO aiPromptTemplateDO = aiPromptTemplateMapper.getByUnicode(MEDICINE_INCOMPATIBILITY_PROMPT_TEMPLATE_UNICODE);
        Flux<ChatResponse> chatResponseFlux = getChatResponseFlux(overAllState, aiPromptTemplateDO, Boolean.FALSE);
        Flux<String> stringFlux = chatResponseFlux.map(chatResponse -> chatResponse.getResult().getOutput().getText());
        String medicineIncompatibility = stringFlux.reduce((s1, s2) -> s1 + "" + s2).block();
        Map<String,Object> resultMap = new HashMap<>();
        resultMap.put(NodeConstant.MEDICINE_INCOMPATIBILITY_NODE, medicineIncompatibility);
        resultMap.put(GraphParamConstant.DRUG_TABOO, medicineIncompatibility);
        resultMap.put(GraphParamConstant.RESPONSE_PARAM, chatResponseFlux);
        log.info("配伍禁忌Action耗时：{}", stopwatch.elapsed());
        return resultMap;
    }
}
