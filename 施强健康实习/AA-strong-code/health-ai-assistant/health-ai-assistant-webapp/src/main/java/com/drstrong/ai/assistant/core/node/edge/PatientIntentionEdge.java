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
 * @author chuangyin
 * @date 2025/10/27 14:01
 * @description 私聊识别患者目前意图边
 */
@Component(value= EdgeConstant.PATIENT_INTENTION_EDGE)
@Slf4j
public class PatientIntentionEdge extends AbstractEdgeAction{

    @Override
    public String apply(OverAllState overAllState) throws Exception {
        Flux<ChatResponse> chatResponseFlux = (Flux<ChatResponse>) overAllState.value(NodeConstant.PATIENT_PRIVATE_INTENT_RECOGNITION_NODE).orElse(null);
        if (Objects.isNull(chatResponseFlux)) {
            return GraphResultConstant.CONSULTATION_DOCTOR;
        }
        Flux<String> stringFlux = chatResponseFlux.map(chatResponse -> chatResponse.getResult().getOutput().getText());
        String questionJudge = stringFlux.reduce((s1, s2) -> s1 + "" + s2).block();
        if (StrUtil.isEmpty(questionJudge)) {
            return GraphResultConstant.CONSULTATION_DOCTOR;
        }
        if (questionJudge.contains(GraphResultConstant.MODIFIED_DATE)) {
            return GraphResultConstant.MODIFIED_DATE;
        }
        if (questionJudge.contains(GraphResultConstant.CONTINUED_PRESCRIPTION)) {
            return GraphResultConstant.CONTINUED_PRESCRIPTION;
        }

        return GraphResultConstant.CONSULTATION_DOCTOR;
    }
}
