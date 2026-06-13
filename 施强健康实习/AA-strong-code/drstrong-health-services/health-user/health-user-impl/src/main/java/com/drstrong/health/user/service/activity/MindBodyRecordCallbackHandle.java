package com.drstrong.health.user.service.activity;

import com.drstrong.health.user.dto.request.ActivityProjectScaleRecordFillRequest;
import com.drstrong.health.user.dto.request.PatientFollowupPhaseRequest;
import com.drstrong.health.user.entity.ActivityProjectScaleRecordEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 心身临观表单填写回调处理器
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 17:19 2025/3/16
 * @description ：心身临观表单填写回调处理器
 */
@Component
@Slf4j
public class MindBodyRecordCallbackHandle implements RecordCallbackHandle {

    @Resource
    private IPatientFollowupPhaseService patientFollowupPhaseService;

    @Override
    public void callback(ActivityProjectScaleRecordFillRequest fillRequest, ActivityProjectScaleRecordEntity entity ) {
        PatientFollowupPhaseRequest patientFollowupPhaseRequest = new PatientFollowupPhaseRequest();
        patientFollowupPhaseRequest.setScaleRecordId(entity.getId());
        patientFollowupPhaseRequest.setScaleContentDetail(fillRequest.getScaleJson());
        patientFollowupPhaseService.updatePatientFollowupPhase(patientFollowupPhaseRequest);
    }
}
