package com.drstrong.health.assistant.performance.role.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.feign.pro.FollowFeignPlus;
import com.drstrong.health.assistant.performance.role.BasePerformanceRole;
import com.drstrong.health.assistant.remote.EmrRemotePlus;
import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import com.drstrong.health.common.request.PatientDiseaseRequest;
import com.drstrong.health.followup.model.dto.FollowUpPlanDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 健管/患者上传有平台随访计划的线下病历；
 */
@Component
@Slf4j
public class PatientDiseaseAndHaveFollowUpPerformanceRole extends BasePerformanceRole {

    @Resource
    private EmrRemotePlus emrRemotePlus;

    @Resource
    private FollowFeignPlus followFeignPlus;

    @Override
    public boolean reachGoal(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        PatientDiseaseRequest patientDiseaseRequest = new PatientDiseaseRequest();
        patientDiseaseRequest.setCreateAtFrom( workCompleteMsg.getDealTime());
        patientDiseaseRequest.setCreateAtTo(workCompleteMsg.getCompleteTime());
        patientDiseaseRequest.setUcPatientId(info.getUcPatientId());
        patientDiseaseRequest.setUcDoctorId(info.getUcDoctorId());
        List<PatientDiseaseDTO> patientDiseaseDTOList = emrRemotePlus.getPatientGroupChatId(patientDiseaseRequest);
        super.saveLog(workCompleteMsg,info,patientDiseaseDTOList);
        patientDiseaseDTOList = patientDiseaseDTOList.stream().filter(i-> Arrays.asList(info.getUcPatientId(),workCompleteMsg.getUcCompleteDoctorAssistantId()).contains(i.getUploaderId())).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(patientDiseaseDTOList)){
            return false;
        }
        List<FollowUpPlanDTO> followUpPlanDTOS = followFeignPlus.selectByOfflineCaseIdList(patientDiseaseDTOList.stream().map(PatientDiseaseDTO::getId).collect(Collectors.toList()));
        super.saveLog(workCompleteMsg,info,followUpPlanDTOS);
        return CollectionUtil.isNotEmpty(followUpPlanDTOS);
    }

}
