package com.drstrong.ai.assistant.core.node.action;

import cn.hutool.core.lang.UUID;
import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.drstrong.ai.assistant.core.graph.GraphFactory;
import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.mapper.AiSceneMapper;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * @Author: zsy
 * @Date: 2025/10/18 15:25
 */
@Component(value = NodeConstant.BUSINESS_WORKFLOW_PROCESSING_NODE)
@Slf4j
public class BusinessWorkflowProcessingAction extends AbstractNodeAction {

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        // 调用各个业务工作流处理
        Chat chat = (Chat) overAllState.data().get(GraphParamConstant.REQUEST_PARAM);
        String bizType = overAllState.data().get(GraphParamConstant.DECISION_EXECUTION_WORKFLOW).toString();
        log.info("业务工作流处理bizType：{}", bizType);
        chat.setBizType(bizType);

        OverAllState businessOverAllState = getOverAllState(chat);
        Map<String, Object> data = businessOverAllState.data();
        Flux<ChatResponse> chatResponseFlux = (Flux<ChatResponse>) data.get(GraphParamConstant.RESPONSE_PARAM);
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put(NodeConstant.BUSINESS_WORKFLOW_PROCESSING_NODE, chatResponseFlux);
        resultMap.put(GraphParamConstant.RESPONSE_PARAM, chatResponseFlux);
        return resultMap;
    }

    @NotNull
    private static OverAllState getOverAllState(Chat chat) {
        try {
            CompiledGraph graph = GraphFactory.getGraphByBizType(chat.getBizType());
            RunnableConfig config = RunnableConfig.builder().threadId(UUID.fastUUID().toString()).build();
            Optional<OverAllState> result = graph.invoke(Map.of
                    (GraphParamConstant.REQUEST_PARAM, chat,
                            GraphParamConstant.QUESTION_PARAM, chat.getUserContent()), config);
            OverAllState overAllState = result.get();
            return overAllState;
        } catch (Exception e) {
            log.error("graph invoke error:{}", e);
            throw new RuntimeException("graph执行失败");
        }
    }

}
