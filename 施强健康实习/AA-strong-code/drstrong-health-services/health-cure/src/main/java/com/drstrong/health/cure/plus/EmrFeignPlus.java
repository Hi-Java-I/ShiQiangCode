package com.drstrong.health.cure.plus;

import com.drstrong.health.common.dto.checklist.ChecklistClinicalDTO;
import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.PatientDiseaseRequest;
import com.drstrong.health.common.vo.checklist.ChecklistSimpleVO;
import com.drstrong.health.cure.feign.EmrFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class EmrFeignPlus {

    @Autowired
    private EmrFeignClient emrFeignClient;

    public List<PatientDiseaseDTO> selectByPatientDiseaseRequestV2(PatientDiseaseRequest patientDiseaseRequest) {
        try {
            log.info("[emr服务调用selectByPatientDiseaseRequestV2请求参数：{}]", patientDiseaseRequest);
            Result<List<PatientDiseaseDTO>> result = emrFeignClient.selectByPatientDiseaseRequestV2(patientDiseaseRequest);
            log.info("[emr服务调用selectByPatientDiseaseRequestV2返回结果：{}]", result);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[emr服务调用异常:selectByPatientDiseaseRequestV2]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public PatientDiseaseDTO getPatientDiseaseById(String patientDiseaseId) {
        try {
            Result<PatientDiseaseDTO> result = emrFeignClient.getPatientDiseaseById(patientDiseaseId);
            log.info("[emr服务调用getPatientDiseaseById返回结果:{}]", result);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            log.error("[emr服务调用异常:getPatientDiseaseById]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public ChecklistSimpleVO uploadMedicalConsultationChecklist(ChecklistClinicalDTO dto) {
        try {
            Result<ChecklistSimpleVO> result = emrFeignClient.uploadMedicalConsultationChecklist(dto);
            log.info("[emr服务调用uploadMedicalConsultationChecklist返回结果:{}]", result);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            log.error("[emr服务调用异常:uploadMedicalConsultationChecklist]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<String> getChecklistImageDetail(Long checklistId) {
        try {
            Result<List<String>> result = emrFeignClient.getChecklistImageDetail(checklistId);
            log.info("[emr服务调用getChecklistImageDetail返回结果:{}]", result);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            log.error("[emr服务调用异常:getChecklistImageDetail]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

}
