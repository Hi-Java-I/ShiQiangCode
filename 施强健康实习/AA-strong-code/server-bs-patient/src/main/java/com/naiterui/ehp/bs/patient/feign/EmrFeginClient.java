package com.naiterui.ehp.bs.patient.feign;

import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.PatientDiseaseRequest;
import com.drstrong.health.common.request.patient.PatientDiseaseCountRequest;
import com.drstrong.health.common.vo.PatientDiseaseCountInfoVo;
import com.naiterui.ehp.bp.support.config.FeignConfiguration;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.patient.dto.emr.HealthInfoDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Date;

/**
 * @author gaolianlgiang
 * @date 2019-09-06 15:26
 * @since 1.0.0
 */
//@FeignClient(name = "health-emr", url = "${ehp.domain.emr}", configuration = FeignConfiguration.class)
@FeignClient(name = "health-emr", configuration = FeignConfiguration.class)
public interface EmrFeginClient {

    /**
     * @param msgSendParamBO
     *
     * @return
     *
     * @throws BusinessException
     */
    @PostMapping("/inner/medicalRecord/getDiseaseContent")
    String getDiseaseContent(
            @RequestParam("doctorId") Long doctorId,
            @RequestParam("patientId") Long patientId,
            @RequestParam("type") Integer type,
            @RequestParam("recordId") String recordId) throws BusinessException;

    @GetMapping("/inner/patient/getIsPatientDiseaseArchiveByDoctorPatientId")
    Integer getIsPatientDiseaseArchiveByDoctorPatientId(@RequestParam("doctorId") Long doctorId, @RequestParam("patientId") Long patientId) throws BusinessException;


    /**
     * 获取患者健康信息
     * @param ucPatientId
     * @return
     */
    @GetMapping("/inner/patient/getPatientHealthInfo")
    HealthInfoDTO getPatientHealthInfo(@RequestParam("ucPatientId") Long ucPatientId);


    @RequestMapping("/inner/patient/checkPatientIsArchive")
    Integer checkPatientIsArchive(@RequestParam("ucDoctorId") Long ucDoctorId,
                                  @RequestParam("ucPatientId") Long ucPatientId);

    @RequestMapping("/inner/patient/checkPatientIsArchiveByBusinessTime")
    Integer checkPatientIsArchiveByBusinessTime(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                @RequestParam("ucPatientId") Long ucPatientId,
                                                @RequestParam("businessTimeTimeStamp") Long businessTimeTimeStamp);


    @RequestMapping("/inner/patient/simpleDetailPre")
    Integer getSimplePreOfflineCaseDetail(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                             @RequestParam("ucPatientId") Long ucPatientId);

    @RequestMapping("/inner/patient/generatePreOfflineCaseId")
    String generatePreOfflineCaseId();

    @GetMapping("/inner/offline/case/selectByPatientDiseaseRequest")
    ResponseVO<PatientDiseaseDTO> selectByPatientDiseaseRequest(@RequestBody PatientDiseaseRequest patientDiseaseRequest);

    @GetMapping("/inner/offline/case/selectSupplementRecentlyResponseVO")
    PatientDiseaseDTO selectSupplementRecentlyResponseVO(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId);

    @PostMapping("/inner/offline/case/patient_disease/count")
    PatientDiseaseCountInfoVo patientDiseaseCount(@RequestBody PatientDiseaseCountRequest patientDiseaseCountRequest);
}
