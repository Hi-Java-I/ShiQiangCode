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
 * @date 2025/10/25 14:58
 * @description 私聊，意图识别医生个人问题边
 */
@Component(value= EdgeConstant.PATIENT_PRIVATE_DOCTOR_QUESTION_EDGE)
@Slf4j
public class PatientPrivateDoctorQuestionEdge extends AbstractEdgeAction {

    @Override
    public String apply(OverAllState overAllState) throws Exception {
        Flux<ChatResponse> chatResponseFlux = (Flux<ChatResponse>) overAllState.value(NodeConstant.PATIENT_PRIVATE_DOCTOR_QUESTION_NODE).orElse(null);
        if (Objects.isNull(chatResponseFlux)) {
            return GraphResultConstant.NO;
        }
        Flux<String> stringFlux = chatResponseFlux.map(chatResponse -> chatResponse.getResult().getOutput().getText());
        String questionJudge = stringFlux.reduce((s1, s2) -> s1 + "" + s2).block();
        if (StrUtil.isEmpty(questionJudge)) {
            return GraphResultConstant.NO;
        }
        if (questionJudge.contains(GraphResultConstant.YES)) {
            return GraphResultConstant.YES;
        }
        return GraphResultConstant.NO;
    }
}
