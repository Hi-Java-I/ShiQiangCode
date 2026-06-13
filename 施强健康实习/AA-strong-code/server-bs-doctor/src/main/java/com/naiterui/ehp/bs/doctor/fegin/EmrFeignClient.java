package com.naiterui.ehp.bs.doctor.fegin;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.naiterui.ehp.bp.bo.emr.MedicalRecordScreenBO;
import com.naiterui.ehp.bp.bo.emr.RecordRecomIdBO;
import com.naiterui.ehp.bp.support.config.FeignConfiguration;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = ServiceNameConstants.EMR, configuration = FeignConfiguration.class)
public interface EmrFeignClient {

    @GetMapping("/inner/checklist/getCheckInfo")
    ResponseVO<Boolean> getCheckInfo(@RequestParam("checkId") Long checkId);


    @RequestMapping("/inner/medicalRecord/requiredFlag")
    Integer getRequiredFlag();


    @RequestMapping("/inner/medicalRecord/screenList")
    List<MedicalRecordScreenBO> getScreenList(@RequestParam Long doctorId, @RequestParam Long patientId);


    @RequestMapping("/inner/medicalRecord/getRecordRecomIdList")
    List<RecordRecomIdBO> getRecordRecomIdList(@RequestParam String recomIds);

    @RequestMapping("/inner/patient/getPatientDiagnosis")
    List<String> getPatientDiagnosis(@RequestParam Long doctorId, @RequestParam Long patientId);

    @RequestMapping("/inner/patient/getPatientDiagnosis/patientProfileId")
    List<String> getPatientDiagnosis(@RequestParam Long doctorId, @RequestParam Long patientId,@RequestParam(required = false) Long patientProfileId);

}
