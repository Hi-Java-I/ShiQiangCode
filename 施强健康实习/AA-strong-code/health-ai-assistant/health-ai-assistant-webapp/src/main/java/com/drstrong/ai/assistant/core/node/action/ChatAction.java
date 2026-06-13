package com.drstrong.ai.assistant.core.node.action;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.core.chatmodel.AbstractChatModel;
import com.drstrong.ai.assistant.model.constants.ChatModelConstant;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import com.drstrong.ai.assistant.pojo.DO.AiPromptTemplateDO;
import com.google.common.base.Stopwatch;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.Map;

/**
 * 普通问答Action
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:19 2025/7/5
 * @description ：普通问答Action
 */
@Component(value = NodeConstant.CHAT_NODE)
@Slf4j
public class ChatAction extends AbstractNodeAction {

    public ChatAction(@Qualifier(ChatModelConstant.STRONG_CHAT_MODEL) AbstractChatModel chatModel) {
        this.chatModel = chatModel;
    }
    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Stopwatch stopwatch = Stopwatch.createStarted();
        AiPromptTemplateDO aiPromptTemplateDO = new AiPromptTemplateDO().setPromptTemplateContext("{" + GraphParamConstant.REQUEST_PARAM + "}");
        Flux<ChatResponse> chatResponseFlux = getChatResponseFlux(overAllState, aiPromptTemplateDO, Boolean.TRUE);
        Map<String,Object> resultMap = new HashMap<>();
        resultMap.put(NodeConstant.CHAT_NODE,chatResponseFlux);
        resultMap.put(GraphParamConstant.RESPONSE_PARAM, chatResponseFlux);
        log.info("普通问答Action耗时：{}", stopwatch.elapsed());
        return resultMap;
    }
}
