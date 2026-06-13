package com.naiterui.ehp.bs.recommend.service.eventTrace.aiTrack;

import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.common.enums.AiSceneStatusTypeEnum;
import com.drstrong.health.common.request.ai.AiSceneRequest;
import com.drstrong.health.common.response.ai.AiSceneResponse;
import com.drstrong.health.eventtrace.enums.BaseEvent;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;
import com.drstrong.health.eventtrace.model.event.factory.BusinessEventRecordFactory;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.recommend.remote.plus.AIAssistantFeignPlus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Configurable;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Configurable
public class AiTrackEventRecordFactory implements BusinessEventRecordFactory {

    private Long ucDoctorId;

    private Long ucPatientId;

    private String sceneCode;

    private AIAssistantFeignPlus aiAssistantFeignPlus;

    /**
     * @see com.drstrong.health.common.enums.AITrackEnum
     */
    private String eventDesc;

    private String textContent;

    public AiTrackEventRecordFactory(Long ucDoctorId, Long ucPatientId, String sceneCode, AIAssistantFeignPlus aiAssistantFeignPlus, String eventDesc, String textContent) {
        this.ucDoctorId = ucDoctorId;
        this.ucPatientId = ucPatientId;
        this.sceneCode = sceneCode;
        this.aiAssistantFeignPlus = aiAssistantFeignPlus;
        this.eventDesc = eventDesc;
        this.textContent = textContent;
    }


    @Override
    public List<BusinessEventRecordAddRequest> buildEventRecord(BaseEvent baseEvent) {
        List<BusinessEventRecordAddRequest> businessEventRecordAddRequestList = Lists.newArrayList();
        BusinessEventRecordAddRequest request = new BusinessEventRecordAddRequest();
        AiSceneRequest aiSceneRequest = getAiSceneRequest();
        List<AiSceneResponse> aiSceneResponses = aiAssistantFeignPlus.aiSceneList(aiSceneRequest);
        if (CollUtil.isEmpty(aiSceneResponses)){
            return Lists.newArrayList();
        }
        AiSceneResponse aiSceneResponse = aiSceneResponses.stream().findFirst().orElse(new AiSceneResponse());
        request.setEventCategory(EventCategoryEnum.AI_TRACK.getCategory());
        request.setBusinessType(sceneCode);
        request.setEventType(sceneCode);
        request.setBusinessId(aiSceneResponse.getId().toString());
        request.setEventReason(eventDesc);
        request.setEventContent(textContent);
        businessEventRecordAddRequestList.add(request);
        return businessEventRecordAddRequestList;
    }

    private AiSceneRequest getAiSceneRequest() {
        AiSceneRequest aiSceneRequest = new AiSceneRequest();
        aiSceneRequest.setSceneCode(sceneCode);
        aiSceneRequest.setPatientUserId(ucPatientId);
        aiSceneRequest.setDoctorUserId(ucDoctorId);
        aiSceneRequest.setOpenState(1);
        List<Integer> statesList = new ArrayList<>();
        statesList.add(AiSceneStatusTypeEnum.PROCEED.getType());
        aiSceneRequest.setSceneStates(statesList);
        return aiSceneRequest;
    }
}
