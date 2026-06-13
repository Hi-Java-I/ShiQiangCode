package com.drstrong.health.assistant.service;

import com.drstrong.health.common.dto.doctorassistant.PatientAddRelationDTO;
import com.drstrong.health.common.response.doctorassistant.AssistantPatientIfCreateResponse;

/**
 * @ClassName IPatientWorkOrderService
 * @Description
 * @Author xuchenkang
 * @Date 2024/9/3 15:19
 */
public interface IPatientWorkOrderService {
    AssistantPatientIfCreateResponse checkIfCreatePrivateChatRightNow(Long ucPatientId, Long ucDoctorId);

    void patientCheckAndAddRelation(PatientAddRelationDTO patientAddRelationDTO);

}
