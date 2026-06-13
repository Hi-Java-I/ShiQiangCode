package com.drstrong.ai.assistant.core.node.edge;

import cn.hutool.core.util.StrUtil;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.core.chatmodel.AbstractChatModel;
import com.drstrong.ai.assistant.core.tools.PatientLabelTool;
import com.drstrong.ai.assistant.core.tools.PrescriptionTool;
import com.drstrong.ai.assistant.mapper.AiPromptTemplateMapper;
import com.drstrong.ai.assistant.model.constants.*;
import com.drstrong.ai.assistant.pojo.DO.AiPromptTemplateDO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 患者提问判断，判断患者的提问是否明确
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:12 2025/7/3
 * @description ：患者提问判断，判断患者的提问是否明确
 */
@Component(value = EdgeConstant.QUESTION_JUDGE_EDGE)
@Slf4j
public class QuestionJudgeEdge extends AbstractEdgeAction {



    @Override
    public String apply(OverAllState overAllState) throws Exception {
        Flux<ChatResponse> chatResponseFlux = (Flux<ChatResponse>) overAllState.value(NodeConstant.QUESTION_JUDGE_NODE).orElse(null);
        if (Objects.isNull(chatResponseFlux)) {
            return GraphResultConstant.QUESTION_JUDGE_UNDEFINED;
        }
        Flux<String> stringFlux = chatResponseFlux.map(chatResponse -> chatResponse.getResult().getOutput().getText());
        String questionJudge = stringFlux.reduce((s1, s2) -> s1 + "" + s2).block();
        if (StrUtil.isEmpty(questionJudge)) {
            return GraphResultConstant.QUESTION_JUDGE_UNDEFINED;
        }
        if (questionJudge.contains(GraphResultConstant.QUESTION_JUDGE_UNDEFINED)) {
            return GraphResultConstant.QUESTION_JUDGE_UNDEFINED;
        }
        return GraphResultConstant.QUESTION_JUDGE_EXPLICIT;
    }

}
