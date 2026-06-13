package com.drstrong.ai.assistant.core.node.action;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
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
 * @date 2025/10/22 15:05
 * @description 复诊日期未确认主动节点
 */
@Component(value = NodeConstant.TRIGGER_UNCONFIRMED_DATE_ACTIVE_GRAPH_SERVICE_NODE)
@Slf4j
public class TriggerUnconfirmedDateActiveGraphServiceNode extends AbstractNodeAction {
    public static final String UNCONFIRMED_DATE_ACTIVE_UNICODE = "unconfirmedDateActive";

    private final AiPromptTemplateMapper aiPromptTemplateMapper;

    public TriggerUnconfirmedDateActiveGraphServiceNode(AiPromptTemplateMapper aiPromptTemplateMapper, @Qualifier(ChatModelConstant.STRONG_CHAT_MODEL) AbstractChatModel chatModel) {
        this.aiPromptTemplateMapper = aiPromptTemplateMapper;
        this.chatModel = chatModel;
    }

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Stopwatch stopwatch = Stopwatch.createStarted();
        AiPromptTemplateDO aiPromptTemplateDO = aiPromptTemplateMapper.getByUnicode(UNCONFIRMED_DATE_ACTIVE_UNICODE);
        Flux<ChatResponse> chatResponseFlux = getChatResponseFlux(overAllState, aiPromptTemplateDO,Boolean.FALSE);
        Map<String,Object> resultMap = new HashMap<>();
        resultMap.put(NodeConstant.TRIGGER_UNCONFIRMED_DATE_ACTIVE_GRAPH_SERVICE_NODE, chatResponseFlux);
        resultMap.put(GraphParamConstant.RESPONSE_PARAM, chatResponseFlux);
        log.info("触发复诊提醒服务耗时：{}", stopwatch.elapsed());
        return resultMap;
    }
}
