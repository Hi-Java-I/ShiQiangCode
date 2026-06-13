package com.drstrong.ai.assistant.core.node.action;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.core.chatmodel.AbstractChatModel;
import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.mapper.AiPromptTemplateMapper;
import com.drstrong.ai.assistant.model.constants.ChatModelConstant;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import com.drstrong.ai.assistant.model.enums.AiSceneConfigCode;
import com.drstrong.ai.assistant.model.enums.BizTypeEnum;
import com.drstrong.ai.assistant.model.enums.SceneStateEnum;
import com.drstrong.ai.assistant.model.request.AiSceneCloseRequest;
import com.drstrong.ai.assistant.model.request.AiSceneListRequest;
import com.drstrong.ai.assistant.model.response.AiSceneResponse;
import com.drstrong.ai.assistant.pojo.DO.AiPromptTemplateDO;
import com.drstrong.ai.assistant.service.AiSceneService;
import com.google.common.base.Stopwatch;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author chuangyin
 * @date 2025/10/18 11:06
 * @description: 复诊提醒，生成三方小结和问诊链接
 */
@Component(value= NodeConstant.REMINDER_SUMMARY_CONSULTATION_NODE)
@Slf4j
public class ReminderSummaryConsultationAction extends AbstractNodeAction{
    public static final String REMINDER_SUMMARY_CONSULTATION_PROMPT_TEMPLATE_UNICODE = "reminderSummaryConsultation";

    private final AiPromptTemplateMapper aiPromptTemplateMapper;
    @Resource
    private AiSceneService aiSceneService;

    public ReminderSummaryConsultationAction(AiPromptTemplateMapper aiPromptTemplateMapper, @Qualifier(ChatModelConstant.STRONG_CHAT_MODEL) AbstractChatModel chatModel) {
        this.aiPromptTemplateMapper = aiPromptTemplateMapper;
        this.chatModel = chatModel;
    }

    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {
        Stopwatch stopwatch = Stopwatch.createStarted();
        AiPromptTemplateDO aiPromptTemplateDO = aiPromptTemplateMapper.getByUnicode(REMINDER_SUMMARY_CONSULTATION_PROMPT_TEMPLATE_UNICODE);
        Flux<ChatResponse> chatResponseFlux = getChatResponseFlux(overAllState, aiPromptTemplateDO, Boolean.TRUE);
        Chat chat = (Chat) overAllState.data().get(GraphParamConstant.REQUEST_PARAM);

        AiSceneListRequest listRequest = new AiSceneListRequest();
        listRequest.setDoctorUserId(chat.getDoctorUcUserId());
        listRequest.setPatientUserId(chat.getPatientUcUserId());
        listRequest.setSceneState(SceneStateEnum.IN_PROGRESS.getState());
        List<AiSceneResponse> aiSceneResponses = aiSceneService.listAiScene(listRequest);
        if (CollUtil.isEmpty(aiSceneResponses)) {
            log.warn("没有进行中的场景，存在异常,patientUserId:{},doctorUserId:{}", chat.getPatientUcUserId(), chat.getDoctorUcUserId());
            throw new RuntimeException("没有进行中的场景，存在异常");
        }
        Boolean flag= Boolean.FALSE;
        if (!aiSceneResponses.get(0).getSceneCode().equals(AiSceneConfigCode.FOLLOW_UP_TRACK.getBizType())) {
            AiSceneCloseRequest closeRequest = new AiSceneCloseRequest();
            closeRequest.setDoctorUserId(chat.getDoctorUcUserId());
            closeRequest.setPatientUserId(chat.getPatientUcUserId());
            closeRequest.setSceneCode(aiSceneResponses.get(0).getSceneCode());
            flag = aiSceneService.closeAiScene(closeRequest);
        }
        log.info("关闭复诊提醒, 场景:{}, 结果:{}", aiSceneResponses.get(0).getSceneCode(), flag ? "成功" : "失败");
        Map<String,Object> resultMap = new HashMap<>();
        resultMap.put(NodeConstant.CUSTOMER_SERVICE_NODE, chatResponseFlux);
        resultMap.put(GraphParamConstant.RESPONSE_PARAM, chatResponseFlux);
        log.info("三方小结和问诊链接服务耗时：{}", stopwatch.elapsed());
        return resultMap;
    }
}
