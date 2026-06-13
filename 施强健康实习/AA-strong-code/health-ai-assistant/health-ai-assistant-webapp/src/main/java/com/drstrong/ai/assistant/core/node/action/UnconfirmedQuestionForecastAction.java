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
 * @Author: zsy
 * @Date: 2025/10/25 10:23
 * 复诊日期未确认问题预测节点
 */
@Component(value = NodeConstant.UNCONFIRMED_QUESTION_FORECAST_NODE)
@Slf4j
public class UnconfirmedQuestionForecastAction extends AbstractNodeAction {

    public static final String UNCONFIRMED_QUESTION_FORECAST_NODE_TEMPLATE_UNICODE = "unconfirmedQuestionForecast";

    private final AiPromptTemplateMapper aiPromptTemplateMapper;

    public UnconfirmedQuestionForecastAction(@Qualifier(ChatModelConstant.STRONG_CHAT_MODEL) AbstractChatModel chatModel,
                                     AiPromptTemplateMapper aiPromptTemplateMapper) {
        this.chatModel = chatModel;
        this.aiPromptTemplateMapper = aiPromptTemplateMapper;
    }

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Stopwatch stopwatch = Stopwatch.createStarted();
        AiPromptTemplateDO aiPromptTemplateDO = aiPromptTemplateMapper.getByUnicode(UNCONFIRMED_QUESTION_FORECAST_NODE_TEMPLATE_UNICODE);
        Flux<ChatResponse> chatResponseFlux = getChatResponseFlux(overAllState, aiPromptTemplateDO, Boolean.TRUE);
        // 判断结果添加入graph上下文
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put(NodeConstant.UNCONFIRMED_QUESTION_FORECAST_NODE, chatResponseFlux);
        resultMap.put(GraphParamConstant.RESPONSE_PARAM, chatResponseFlux);
        log.info("复诊日期未确认问题预测耗时: {}", stopwatch.elapsed());
        return resultMap;
    }
}