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
 * @Author Zan
 * @Create 2025/11/22 14:53
 * @ClassName: ScaleFillResultAction
 * @Description : 量表测评结果action
 */
@Component(value = NodeConstant.SCALE_FILL_RESULT_NODE)
@Slf4j
public class ScaleFillResultAction extends AbstractNodeAction {

    public static final String SCALE_WARN_CONTENT_PROMPT_TEMPLATE_UNICODE = "scaleFillResult";

    private final AiPromptTemplateMapper aiPromptTemplateMapper;

    public ScaleFillResultAction(AiPromptTemplateMapper aiPromptTemplateMapper,
                                 @Qualifier(ChatModelConstant.STRONG_CHAT_MODEL) AbstractChatModel chatModel) {
        this.aiPromptTemplateMapper = aiPromptTemplateMapper;
        this.chatModel = chatModel;
    }

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Stopwatch stopwatch = Stopwatch.createStarted();
        AiPromptTemplateDO aiPromptTemplateDO = aiPromptTemplateMapper.getByUnicode(SCALE_WARN_CONTENT_PROMPT_TEMPLATE_UNICODE);
        Flux<ChatResponse> chatResponseFlux = getChatResponseFlux(overAllState, aiPromptTemplateDO, Boolean.FALSE);
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put(NodeConstant.SCALE_FILL_RESULT_NODE, chatResponseFlux);
        resultMap.put(GraphParamConstant.RESPONSE_PARAM, chatResponseFlux);
        log.info("量表测评结果（温暖话术+药品推荐理由）节点耗时：{}", stopwatch.stop());
        return resultMap;
    }
}
