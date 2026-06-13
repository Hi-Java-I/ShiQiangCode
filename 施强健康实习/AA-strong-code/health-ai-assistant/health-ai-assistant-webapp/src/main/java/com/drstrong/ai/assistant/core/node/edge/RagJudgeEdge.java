package com.drstrong.ai.assistant.core.node.edge;

import cn.hutool.core.util.StrUtil;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import com.drstrong.ai.assistant.model.constants.EdgeConstant;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.GraphResultConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.Map;
import java.util.Objects;

/**
 * rag判断edge
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:22 2025/7/10
 * @description ：rag判断edge
 */
@Component(value = EdgeConstant.RAG_JUDGE_EDGE)
@Slf4j
public class RagJudgeEdge extends AbstractEdgeAction {

    @Override
    public String apply(OverAllState overAllState) throws Exception {
        Flux<ChatResponse> chatResponseFlux = (Flux<ChatResponse>) overAllState.value(NodeConstant.RAG_JUDGE_NODE).orElse(null);
        if (Objects.isNull(chatResponseFlux)) {
            return GraphResultConstant.YES;
        }
        Flux<String> stringFlux = chatResponseFlux.map(chatResponse -> chatResponse.getResult().getOutput().getText());
        String presPayIntention = stringFlux.reduce((s1, s2) -> s1 + "" + s2).block();
        if (StrUtil.isEmpty(presPayIntention)) {
            return GraphResultConstant.YES;
        }
        if (presPayIntention.contains(GraphResultConstant.NO)) {
            overAllState.input(Map.of(GraphParamConstant.KNOWLEDGE_PARAM, "暂无"));
            return GraphResultConstant.NO;
        }
        return GraphResultConstant.YES;
    }
}
