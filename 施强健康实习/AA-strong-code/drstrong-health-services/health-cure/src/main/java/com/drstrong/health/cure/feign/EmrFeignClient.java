package com.drstrong.health.cure.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.checklist.ChecklistClinicalDTO;
import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.PatientDiseaseRequest;
import com.drstrong.health.common.vo.checklist.ChecklistSimpleVO;
import com.drstrong.health.cure.vo.old.ResponseVO;
import com.drstrong.health.cure.vo.patient.DiseaseVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author liping
 * @since 2022/6/6
 */
@FeignClient(name = ServiceNameConstants.EMR)
public interface EmrFeignClient {

    /**
     * 查询就医记录详情
     * @param id
     * @return
     * @throws BusinessException
     */
    @PostMapping("/inner/doctor-assistant/record/detail")
    ResponseVO<DiseaseVO> getRecordDetail(@RequestParam("id") String id) throws BusinessException;

    @PostMapping("/inner/offline/case/v2/selectByPatientDiseaseRequest")
    Result<List<PatientDiseaseDTO>> selectByPatientDiseaseRequestV2(@RequestBody PatientDiseaseRequest patientDiseaseRequest);

    @PostMapping("/inner/offline/case/getPatientDiseaseById")
    Result<PatientDiseaseDTO> getPatientDiseaseById(@RequestParam("patientDiseaseId") String patientDiseaseId);

    @PostMapping("/inner/checklist/upload/medicalConsultation")
    Result<ChecklistSimpleVO> uploadMedicalConsultationChecklist(@RequestBody ChecklistClinicalDTO dto);

    @GetMapping("/inner/checklist/getChecklistImageDetail")
    Result<List<String>> getChecklistImageDetail(@RequestParam("checklistId") Long checklistId);

}
