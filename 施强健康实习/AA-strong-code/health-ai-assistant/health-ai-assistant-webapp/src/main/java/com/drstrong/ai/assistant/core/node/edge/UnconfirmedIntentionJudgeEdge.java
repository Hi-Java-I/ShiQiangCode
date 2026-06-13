package com.drstrong.ai.assistant.core.node.edge;

import cn.hutool.core.util.StrUtil;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.model.constants.EdgeConstant;
import com.drstrong.ai.assistant.model.constants.GraphResultConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.Objects;

/**
 * @Author: zsy
 * @Date: 2025/10/25 10:31
 * 复诊日期未确认意图判断边
 */
@Component(value = EdgeConstant.UNCONFIRMED_INTENTION_JUDGE_EDGE)
@Slf4j
public class UnconfirmedIntentionJudgeEdge extends AbstractEdgeAction {
    @Override
    public String apply(OverAllState overAllState) throws Exception {
        Flux<ChatResponse> chatResponseFlux = (Flux<ChatResponse>) overAllState.value(NodeConstant.UNCONFIRMED_INTENTION_JUDGE_NODE).orElse(null);
        if (Objects.isNull(chatResponseFlux)) {
            return GraphResultConstant.CONFIRM_FOLLOW_UP_DATE;
        }
        Flux<String> stringFlux = chatResponseFlux.map(chatResponse -> chatResponse.getResult().getOutput().getText());
        String questionJudge = stringFlux.reduce((s1, s2) -> s1 + "" + s2).block();
        if (StrUtil.isEmpty(questionJudge)) {
            return GraphResultConstant.CONFIRM_FOLLOW_UP_DATE;
        }
        if (questionJudge.contains(GraphResultConstant.FOLLOW_UP_NOT_REQUIRED)) {
            return GraphResultConstant.FOLLOW_UP_NOT_REQUIRED;
        }
        return GraphResultConstant.CONFIRM_FOLLOW_UP_DATE;
    }
}
