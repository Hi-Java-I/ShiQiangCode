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
 * @Author: xck
 * @Date: 2025/11/03 10:31
 * 填写诊断及复诊日期-老患者意图判断边
 */
@Component(value = EdgeConstant.SUPPLEMENT_PATIENT_INTENTION_EDGE)
@Slf4j
public class SupplementPatientIntentionJudgeEdge extends AbstractEdgeAction {
    @Override
    public String apply(OverAllState overAllState) throws Exception {
        Flux<ChatResponse> chatResponseFlux = (Flux<ChatResponse>) overAllState.value(NodeConstant.SUPPLEMENT_PATIENT_INTENT_NODE).orElse(null);
        if (Objects.isNull(chatResponseFlux)) {
            return GraphResultConstant.SUPPLEMENT_CONSULT;
        }
        Flux<String> stringFlux = chatResponseFlux.map(chatResponse -> chatResponse.getResult().getOutput().getText());
        String questionJudge = stringFlux.reduce((s1, s2) -> s1 + "" + s2).block();
        if (StrUtil.isEmpty(questionJudge)) {
            return GraphResultConstant.SUPPLEMENT_CONSULT;
        }
        if (questionJudge.contains(GraphResultConstant.SUPPLEMENT_CONSULT)) {
            return GraphResultConstant.SUPPLEMENT_CONSULT;
        }
        if (questionJudge.contains(GraphResultConstant.SUPPLEMENT_ACTION)) {
            return GraphResultConstant.SUPPLEMENT_ACTION;
        }
        if (questionJudge.contains(GraphResultConstant.SUPPLEMENT_PRESCRIPTION)) {
            return GraphResultConstant.SUPPLEMENT_PRESCRIPTION;
        }
        return GraphResultConstant.SUPPLEMENT_CONSULT;
    }
}
