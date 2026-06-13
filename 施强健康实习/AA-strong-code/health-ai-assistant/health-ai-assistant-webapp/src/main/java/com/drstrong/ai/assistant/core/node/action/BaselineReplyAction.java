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
 * 大模型法官action
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:13 2025/7/5
 * @description ：大模型法官action
 */
@Component(value = NodeConstant.BASELINE_REPLY_NODE)
@Slf4j
public class BaselineReplyAction extends AbstractNodeAction{
    public static final String BASELINE_REPLY_PROMPT_TEMPLATE_UNICODE = "BaselineReply";

    private final AiPromptTemplateMapper aiPromptTemplateMapper;

    public BaselineReplyAction(AiPromptTemplateMapper aiPromptTemplateMapper,
                               @Qualifier(ChatModelConstant.STRONG_CHAT_MODEL) AbstractChatModel chatModel) {
        this.aiPromptTemplateMapper = aiPromptTemplateMapper;
        this.chatModel = chatModel;
    }

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Stopwatch stopwatch = Stopwatch.createStarted();
        AiPromptTemplateDO aiPromptTemplateDO = aiPromptTemplateMapper.getByUnicode(BASELINE_REPLY_PROMPT_TEMPLATE_UNICODE);
        Flux<ChatResponse> chatResponseFlux = getChatResponseFlux(overAllState, aiPromptTemplateDO, Boolean.FALSE);
        Flux<String> stringFlux = chatResponseFlux.map(chatResponse -> chatResponse.getResult().getOutput().getText());
        String baselineReply = stringFlux.reduce((s1, s2) -> s1 + "" + s2).block();
        Map<String,Object> resultMap = new HashMap<>();
        resultMap.put(NodeConstant.BASELINE_REPLY_NODE, baselineReply);
        resultMap.put(GraphParamConstant.RESPONSE_PARAM, baselineReply);
        resultMap.put(GraphParamConstant.BASELINE_REPLY_PARAM, baselineReply);
        log.info("基线回复Action耗时：{}", stopwatch.elapsed());
        return resultMap;
    }
}
