package com.drstrong.ai.assistant.core.node.edge;

import cn.hutool.core.util.StrUtil;
import com.alibaba.cloud.ai.graph.OverAllState;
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
 * @author chuangyin
 * @date 2025/10/20 14:50
 * @description: 判断是否需要RAG检索边
 */
@Component(value = EdgeConstant.REMINDER_RAG_JUDGE_EDGE)
@Slf4j
public class ReminderRagJudgeEdge extends AbstractEdgeAction {

    @Override
    public String apply(OverAllState overAllState) throws Exception {
        Flux<ChatResponse> chatResponseFlux = (Flux<ChatResponse>) overAllState.value(NodeConstant.REMINDER_RAG_JUDGE_NODE).orElse(null);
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
