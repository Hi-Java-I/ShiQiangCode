package com.drstrong.ai.assistant.core.node.edge;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.model.constants.EdgeConstant;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.GraphResultConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import com.drstrong.ai.assistant.model.enums.AiSceneConfigCode;
import com.drstrong.ai.assistant.model.enums.SceneStateEnum;
import com.drstrong.ai.assistant.model.request.AiSceneCloseRequest;
import com.drstrong.ai.assistant.model.request.AiSceneListRequest;
import com.drstrong.ai.assistant.model.response.AiSceneResponse;
import com.drstrong.ai.assistant.service.AiSceneService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Objects;

/**
 * @author chuangyin
 * @date 2025/10/17 16:45
 * @description: 复诊提醒疗效意图情况判断
 */
@Component(value= EdgeConstant.REMINDER_CLEAR_EFFICACY_JUDGE_EDGE)
@Slf4j
public class ReminderClearEfficacyJudgeEdge extends AbstractEdgeAction{
    @Resource
    private AiSceneService aiSceneService;

    @Override
    public String apply(OverAllState overAllState) throws Exception {
        Flux<ChatResponse> chatResponseFlux = (Flux<ChatResponse>) overAllState.value(NodeConstant.REMINDER_CLEAR_EFFICACY_JUDGE_NODE).orElse(null);
        if (Objects.isNull(chatResponseFlux)) {
            return GraphResultConstant.REMINDER_UNCLEAR;
        }
        Flux<String> stringFlux = chatResponseFlux.map(chatResponse -> chatResponse.getResult().getOutput().getText());
        String questionJudge = stringFlux.reduce((s1, s2) -> s1 + "" + s2).block();
        if (StrUtil.isEmpty(questionJudge)) {
            return GraphResultConstant.REMINDER_UNCLEAR;
        }

        Chat chat = (Chat) overAllState.data().get(GraphParamConstant.REQUEST_PARAM);
        AiSceneListRequest listRequest = new AiSceneListRequest();
        listRequest.setDoctorUserId(chat.getDoctorUcUserId());
        listRequest.setPatientUserId(chat.getPatientUcUserId());
        listRequest.setSceneState(SceneStateEnum.IN_PROGRESS.getState());
        List<AiSceneResponse> aiSceneResponses = aiSceneService.listAiScene(listRequest);
        if (CollUtil.isEmpty(aiSceneResponses)) {
            log.warn("REMINDER_CLEAR_EFFICACY_JUDGE_EDGE没有进行中的场景，采用兜底处理，返回不清晰. patientUserId:{}, doctorUserId:{}", chat.getPatientUcUserId(), chat.getDoctorUcUserId());
            return GraphResultConstant.REMINDER_UNCLEAR;
        }
        if (aiSceneResponses.get(0).getSceneCode().equals(AiSceneConfigCode.FOLLOW_UP_TRACK.getBizType()) && questionJudge.contains(GraphResultConstant.REMINDER_POSITIVE)) {
            return GraphResultConstant.TRACK_POSITIVE;
        }

        if (aiSceneResponses.get(0).getSceneCode().equals(AiSceneConfigCode.FOLLOW_UP_TRACK.getBizType()) && questionJudge.contains(GraphResultConstant.REMINDER_NEGATIVE))  {
            return GraphResultConstant.TRACK_NEGATIVE;
        }


        if (questionJudge.contains(GraphResultConstant.REMINDER_POSITIVE)) {
            return GraphResultConstant.REMINDER_POSITIVE;
        }
        if (questionJudge.contains(GraphResultConstant.REMINDER_NEGATIVE)) {
            return GraphResultConstant.REMINDER_NEGATIVE;
        }
        return GraphResultConstant.REMINDER_UNCLEAR;
    }
}
