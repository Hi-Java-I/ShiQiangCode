package com.drstrong.ai.assistant.core.node.action;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.core.chatmodel.AbstractChatModel;
import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.mapper.AiPromptTemplateMapper;
import com.drstrong.ai.assistant.mapper.AiSceneConfigMapper;
import com.drstrong.ai.assistant.model.constants.ChatModelConstant;
import com.drstrong.ai.assistant.model.constants.GraphConstant;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import com.drstrong.ai.assistant.pojo.DO.AiPromptTemplateDO;
import com.drstrong.ai.assistant.pojo.DO.AiSceneConfigDO;
import com.drstrong.ai.assistant.service.AiSceneService;
import com.google.common.base.Stopwatch;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @Author: zsy
 * @Date: 2025/10/18 15:26
 */
@Component(value = NodeConstant.ENABLE_SCENE_DECISION_JUDGE_NODE)
@Slf4j
public class EnableSceneDecisionJudgeAction extends AbstractNodeAction {

    public static final String ENABLE_SCENE_DECISION_JUDGE_TEMPLATE_UNICODE = "enableSceneDecision";

    private final AiPromptTemplateMapper aiPromptTemplateMapper;

    public EnableSceneDecisionJudgeAction(@Qualifier(ChatModelConstant.STRONG_7B_CHAT_MODEL) AbstractChatModel chatModel,
                                          AiPromptTemplateMapper aiPromptTemplateMapper) {
        this.chatModel = chatModel;
        this.aiPromptTemplateMapper = aiPromptTemplateMapper;
    }

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        // 启用中的智能体进行意图识别
        Stopwatch stopwatch = Stopwatch.createStarted();
        Map<String, Object> resultMap = new HashMap<>();
        AiPromptTemplateDO aiPromptTemplateDO = aiPromptTemplateMapper.getByUnicode(ENABLE_SCENE_DECISION_JUDGE_TEMPLATE_UNICODE);
        Flux<ChatResponse> chatResponseFlux = getChatResponseFlux(overAllState, aiPromptTemplateDO, Boolean.FALSE);
//        Flux<String> stringFlux = chatResponseFlux.map(chatResponse -> chatResponse.getResult().getOutput().getText());
//        String baselineReply = stringFlux.collectList().map(list -> String.join("", list)).block();
//        log.info("启用中的智能体进行意图识别判断结果：{}", baselineReply);
//        AiSceneConfigDO aiSceneConfigDO = aiSceneConfigMapper.getBySceneCode(baselineReply);
//        String graphCode = Objects.nonNull(aiSceneConfigDO) ? aiSceneConfigDO.getGraphCode() : GraphConstant.PATIENT_PRIVATE_CHAT_WORKFLOW_GRAPH;
        // 场景状态修改为进行中
//        if (Objects.nonNull(aiSceneConfigDO)) {
//            Chat chat = (Chat) overAllState.data().get(GraphParamConstant.REQUEST_PARAM);
//            aiSceneService.inProgressAiScene(baselineReply, chat.getPatientUcUserId(), chat.getDoctorUcUserId());
//        }
        resultMap.put(GraphParamConstant.RESPONSE_PARAM, chatResponseFlux);
        log.info("启用中的智能体进行意图识别判断Action耗时：{}", stopwatch.elapsed());
        return resultMap;
    }
}
