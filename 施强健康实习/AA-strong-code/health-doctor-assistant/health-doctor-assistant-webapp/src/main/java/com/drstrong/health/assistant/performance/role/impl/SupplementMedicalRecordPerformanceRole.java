package com.drstrong.health.assistant.performance.role.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.performance.role.BasePerformanceRole;
import com.drstrong.health.assistant.remote.EmrRemotePlus;
import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import com.drstrong.health.common.request.PatientDiseaseRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 健管补充诊疗记录 并设置复诊日期
 */
@Component
@Slf4j
public class SupplementMedicalRecordPerformanceRole extends BasePerformanceRole {

    @Resource
    private EmrRemotePlus emrRemotePlus;

    @Override
    public boolean reachGoal(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        PatientDiseaseRequest patientDiseaseRequest = new PatientDiseaseRequest();
        patientDiseaseRequest.setCreateAtFrom( workCompleteMsg.getDealTime());
        patientDiseaseRequest.setCreateAtTo(workCompleteMsg.getCompleteTime());
        patientDiseaseRequest.setUcPatientId(info.getUcPatientId());
        patientDiseaseRequest.setUcDoctorId(info.getUcDoctorId());
        List<PatientDiseaseDTO> patientDiseaseDTOList = emrRemotePlus.getPatientGroupChatId(patientDiseaseRequest);
        // 过滤出 健管上传的诊疗记录 且 有复诊日期的数据
        patientDiseaseDTOList = patientDiseaseDTOList.stream().filter(i -> i.getReserveId() != null
                && i.getUploaderType() != null && AccountTypeEnum.isDoctorAssistant(i.getUploaderType())).collect(Collectors.toList());
        super.saveLog(workCompleteMsg,info,patientDiseaseDTOList);
        return CollectionUtil.isNotEmpty(patientDiseaseDTOList);
    }

}
