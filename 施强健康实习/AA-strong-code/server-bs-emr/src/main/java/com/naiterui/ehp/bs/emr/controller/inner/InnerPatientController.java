package com.naiterui.ehp.bs.emr.controller.inner;

import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bs.emr.service.IPatientCaseService;
import com.naiterui.ehp.bs.emr.service.IPhrHealthInfoService;
import com.naiterui.ehp.bs.emr.service.offlinecase.IPatientDiseasePreService;
import com.naiterui.ehp.bs.emr.vo.health.HealthInfoVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;
import java.util.Set;


@Validated
@RestController
@RequestMapping("/inner/patient")
public class InnerPatientController {
    public static final Logger LOGGER = LoggerFactory.getLogger(InnerPatientController.class);

    @Autowired
    private IPatientCaseService patientCaseService;

    @Autowired
    private IPhrHealthInfoService phrHealthInfoService;

    @Autowired
    private IPatientDiseasePreService patientDiseasePreService;

    @RequestMapping("/getIsPatientDiseaseArchiveByDoctorPatientId")
    public ResponseVO<Integer> getIsPatientDiseaseArchiveByDoctorPatientId(@RequestParam("doctorId") Long doctorId,
                                                                          @RequestParam("patientId") Long patientId) {
        return PublicService.returnResponseVO(patientCaseService.getIsPatientDiseaseArchiveByDoctorIdAndPatientId(doctorId, patientId));
    }



    @RequestMapping("/getPatientHealthInfo")
    public ResponseVO<HealthInfoVO> getPatientHealthInfo(@RequestParam("ucPatientId") Long ucPatientId) {
        return PublicService.returnResponseVO(phrHealthInfoService.getPatientHealthInfo(ucPatientId));
    }

    @RequestMapping("/getPatientDiagnosis")
    public ResponseVO<List<String>> getPatientDiagnosis(@RequestParam("doctorId") Long doctorId,
                                                        @RequestParam("patientId") Long patientId) {
        return PublicService.returnResponseVO(patientCaseService.getPatientDiagnosis(patientId, doctorId));
    }

    @RequestMapping("/getPatientDiagnosis/patientProfileId")
     public ResponseVO<List<String>> getPatientDiagnosis(@RequestParam Long doctorId, @RequestParam Long patientId, @RequestParam(required = false) Long patientProfileId) {
        return PublicService.returnResponseVO(patientCaseService.getPatientDiagnosis(patientId, doctorId, patientProfileId));
    }



    @RequestMapping("/checkPatientIsArchive")
    public ResponseVO<Integer> checkPatientIsArchive(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                     @RequestParam("ucPatientId") Long ucPatientId) {
        return PublicService.returnResponseVO(patientCaseService.checkPatientIsArchive(ucDoctorId,ucPatientId));
    }

    @RequestMapping("/checkPatientIsArchiveByBusinessTime")
    public ResponseVO<Integer> checkPatientIsArchiveByBusinessTime(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                                   @RequestParam("ucPatientId") Long ucPatientId,
                                                                   @RequestParam("businessTimeTimeStamp") Long businessTimeTimeStamp) {
        return PublicService.returnResponseVO(patientCaseService.checkPatientIsArchiveByBusinessTime(ucDoctorId, ucPatientId, businessTimeTimeStamp));
    }

    @RequestMapping("/simpleDetailPre")
    public ResponseVO<Integer> getSimplePreOfflineCaseDetail(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                     @RequestParam("ucPatientId") Long ucPatientId) {
        AssertUtils.notNull(ucDoctorId, "医生用户中心id不能为空");
        AssertUtils.notNull(ucPatientId, "患者用户中心id不能为空");
        return PublicService.returnResponseVO(patientDiseasePreService.getPreOfflineCaseDetailByUcUserId(ucDoctorId, ucPatientId).getPreOfflineIsExist());
    }

    @RequestMapping("/generatePreOfflineCaseId")
    public ResponseVO<String> generatePreOfflineCaseId() {
        return PublicService.returnResponseVO(patientDiseasePreService.generatePreOfflineCaseId());
    }

    @GetMapping("/getUseRequireFeeConfigDoctorIds")
    public ResponseVO<Set<Long>> getUseRequireFeeConfigDoctorIds() {
        return PublicService.returnResponseVO(patientCaseService.getUseRequireFeeConfigDoctorIds());
    }

}
