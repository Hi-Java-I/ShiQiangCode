package com.drstrong.ai.assistant.core.node.edge;

import cn.hutool.core.util.StrUtil;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.core.chatmodel.AbstractChatModel;
import com.drstrong.ai.assistant.gateway.RecommendGateway;
import com.drstrong.ai.assistant.model.constants.ChatModelConstant;
import com.drstrong.ai.assistant.model.constants.EdgeConstant;
import com.drstrong.ai.assistant.model.constants.GraphResultConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.Objects;

/**
 * 安全回复edge
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 17:42 2025/7/12
 * @description ：安全回复edge
 */
@Component(value = EdgeConstant.ANSWER_PROTECT_JUDGE_EDGE)
@Slf4j
public class AnswerProtectJudgeEdge extends AbstractEdgeAction {

    public AnswerProtectJudgeEdge(@Qualifier(ChatModelConstant.STRONG_7B_CHAT_MODEL) AbstractChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @Override
    public String apply(OverAllState overAllState) throws Exception {
        Flux<ChatResponse> chatResponseFlux = (Flux<ChatResponse>) overAllState.value(NodeConstant.ANSWER_PROTECT_JUDGE_NODE).orElse(null);
        if (Objects.isNull(chatResponseFlux)) {
            return GraphResultConstant.NO;
        }
        Flux<String> stringFlux = chatResponseFlux.map(chatResponse -> chatResponse.getResult().getOutput().getText());
        String answerProtectJudgeResult = stringFlux.reduce((s1, s2) -> s1 + "" + s2).block();
        if (StrUtil.isEmpty(answerProtectJudgeResult)) {
            return GraphResultConstant.NO;
        }
        if (answerProtectJudgeResult.contains(GraphResultConstant.YES)) {
            return GraphResultConstant.YES;
        }
        return GraphResultConstant.NO;
    }
}
