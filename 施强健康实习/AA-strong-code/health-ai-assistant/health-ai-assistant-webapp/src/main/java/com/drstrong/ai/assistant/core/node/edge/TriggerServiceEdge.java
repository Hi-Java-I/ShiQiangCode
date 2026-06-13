package com.drstrong.ai.assistant.core.node.edge;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.core.chatmodel.AbstractChatModel;
import com.drstrong.ai.assistant.model.constants.ChatModelConstant;
import com.drstrong.ai.assistant.model.constants.EdgeConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import com.drstrong.ai.assistant.service.AiSceneService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 触发服务edge
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 14:54 2025/7/5
 * @description ：触发服务edge
 */
@Component(value = EdgeConstant.TRIGGER_SERVICE_EDGE)
@Slf4j
public class TriggerServiceEdge extends AbstractEdgeAction {

    private final AiSceneService aiSceneService;

    public TriggerServiceEdge(AiSceneService aiSceneService,
                              @Qualifier(ChatModelConstant.STRONG_7B_CHAT_MODEL) AbstractChatModel chatModel) {
        this.aiSceneService = aiSceneService;
        this.chatModel =  chatModel;
    }

    @Override
    public String apply(OverAllState overAllState) throws Exception {
        Map<String,Object> resultMap = new HashMap<>();
        resultMap.put(EdgeConstant.TRIGGER_SERVICE_EDGE,"prescription");
        overAllState.input(resultMap);
        return "prescription";
    }
}
