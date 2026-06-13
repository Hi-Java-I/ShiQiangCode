package com.drstrong.ai.assistant.core.node.action;

import cn.hutool.core.util.RandomUtil;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.core.chatmodel.AbstractChatModel;
import com.drstrong.ai.assistant.mapper.AiPromptTemplateMapper;
import com.drstrong.ai.assistant.model.constants.ChatModelConstant;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import com.drstrong.ai.assistant.pojo.DO.AiPromptTemplateDO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.Map;

/**
 * 问题预测action
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:35 2025/7/3
 * @description ：问题预测action
 */
@Component(value = NodeConstant.QUESTION_FORECAST_NODE)
@Slf4j
public class QuestionForecastAction extends AbstractNodeAction {

    public static final String QUERY_FORECAST_PROMPT_TEMPLATE_UNICODE = "questionForecast";
    private final AiPromptTemplateMapper aiPromptTemplateMapper;

    public QuestionForecastAction(AiPromptTemplateMapper aiPromptTemplateMapper,
                                  @Qualifier(ChatModelConstant.STRONG_7B_CHAT_MODEL) AbstractChatModel chatModel) {
        this.aiPromptTemplateMapper = aiPromptTemplateMapper;
        this.chatModel = chatModel;
    }

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        AiPromptTemplateDO aiPromptTemplateDO = aiPromptTemplateMapper.getByUnicode(QUERY_FORECAST_PROMPT_TEMPLATE_UNICODE);
        //添加标签随机值
        boolean label = RandomUtil.randomBoolean();
        overAllState.input(Map.of(GraphParamConstant.LABEL_RESULT, label));
        Flux<ChatResponse> chatResponseFlux = getChatResponseFlux(overAllState, aiPromptTemplateDO, Boolean.TRUE);
        // 判断结果添加入graph上下文
        Map<String,Object> resultMap = new HashMap<>();
        resultMap.put(NodeConstant.QUESTION_FORECAST_NODE, chatResponseFlux);
        resultMap.put(GraphParamConstant.RESPONSE_PARAM, chatResponseFlux);
        return resultMap;
    }
}
