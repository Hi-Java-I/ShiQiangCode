package com.drstrong.ai.assistant.core.node.action;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.core.chatmodel.AbstractChatModel;
import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.gateway.RecommendGateway;
import com.drstrong.ai.assistant.mapper.AiPromptTemplateMapper;
import com.drstrong.ai.assistant.model.constants.ChatModelConstant;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import com.drstrong.ai.assistant.model.enums.SceneStateEnum;
import com.drstrong.ai.assistant.model.request.AiSceneCloseRequest;
import com.drstrong.ai.assistant.model.request.AiSceneListRequest;
import com.drstrong.ai.assistant.model.request.AiSceneSaveRequest;
import com.drstrong.ai.assistant.model.response.AiSceneResponse;
import com.drstrong.ai.assistant.pojo.DO.AiPromptTemplateDO;
import com.drstrong.ai.assistant.service.AiSceneService;
import com.google.common.base.Stopwatch;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import reactor.core.publisher.Flux;

import java.util.*;

/**
 * @author chuangyin
 * @date 2025/10/27 14:57
 * @description 私聊切补充诊疗记录
 */
@Component(value = NodeConstant.PATIENT_PRIVATE_TRANSFORM_TREATMENT_RECORD_NODE)
@Slf4j
public class PatientPrivateTransformTreatmentRecordAction extends AbstractNodeAction {

    public static final String SUPPLEMENTARY_MEDICAL_RECORDS = "supplementMedicalRecord_issuance";
    public static final String FOLLOWUP_REMINDER_ISSUANCE ="followupReminder_issuance";
    @Resource
    private RecommendGateway recommendGateway;
    @Resource
    private AiSceneService aiSceneService;


    @Override
    public Map<String, Object> apply(OverAllState overAllState) throws Exception {

        // 从overAllState中获取Chat对象
        Optional<Chat> chatOptional = overAllState.value(GraphParamConstant.REQUEST_PARAM, Chat.class);

        if (chatOptional.isPresent()) {
            Chat chat = chatOptional.get();
            Long ucPatientId = chat.getPatientUcUserId();
            Long ucDoctorId = chat.getDoctorUcUserId();

            //先查有没有进行中的智能体，有的话关闭
            AiSceneListRequest listRequest = new AiSceneListRequest();
            listRequest.setDoctorUserId(ucDoctorId);
            listRequest.setPatientUserId(ucPatientId);
            listRequest.setSceneState(SceneStateEnum.IN_PROGRESS.getState());
            List<AiSceneResponse> aiSceneResponses = aiSceneService.listAiScene(listRequest);
            if (CollectionUtils.isEmpty(aiSceneResponses)) {
                log.info("没有进行的智能体");
            }
            if (Objects.equals(aiSceneResponses.get(0).getSceneCode(),FOLLOWUP_REMINDER_ISSUANCE)) {
                AiSceneCloseRequest closeRequest = new AiSceneCloseRequest();
                closeRequest.setDoctorUserId(ucDoctorId);
                closeRequest.setPatientUserId(ucPatientId);
                closeRequest.setSceneCode(aiSceneResponses.get(0).getSceneCode());
                //关闭智能体
                aiSceneService.closeAiScene(closeRequest);
            }
            if (ucPatientId != null && ucDoctorId != null) {
                AiSceneSaveRequest aiSceneSaveRequest = new AiSceneSaveRequest();
                aiSceneSaveRequest.setDoctorUserId(ucDoctorId);
                aiSceneSaveRequest.setPatientUserId(ucPatientId);
                aiSceneSaveRequest.setSceneCode(SUPPLEMENTARY_MEDICAL_RECORDS);
                recommendGateway.saveAiAgentAndMsgSendCommonService(aiSceneSaveRequest);
                log.info("私聊切补充诊疗记录-调用saveAiAgentAndMsgSendCommonService成功, ucPatientId:{}, ucDoctorId:{}", ucPatientId, ucDoctorId);
            } else {
                log.warn("私聊切补充诊疗记录-缺少必要参数, ucPatientId:{}, ucDoctorId:{}", ucPatientId, ucDoctorId);
            }
        } else {
            log.warn("私聊切补充诊疗记录-未找到Chat对象");
        }
        return new HashMap<>();
    }
}