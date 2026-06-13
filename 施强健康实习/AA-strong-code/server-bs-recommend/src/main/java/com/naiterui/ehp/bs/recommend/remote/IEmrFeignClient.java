package com.naiterui.ehp.bs.recommend.remote;


import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.checklist.ChecklistClinicalDTO;
import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.PatientDiseaseRequest;
import com.drstrong.health.common.vo.checklist.ChecklistSimpleVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.naiterui.ehp.bp.bo.emr.DrRecordIdBO;
import com.naiterui.ehp.bp.bo.emr.MedicalRecordBO;
import com.naiterui.ehp.bp.bo.emr.MedicalRecordDoctorBO;
import com.naiterui.ehp.bp.bo.emr.params.DrCaseParams;
import com.naiterui.ehp.bp.bo.emr.params.RevisitNoticeParamBO;
import com.naiterui.ehp.bp.support.config.FeignConfiguration;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.controller.request.SimpleIdRequest;
import com.naiterui.ehp.bs.recommend.controller.v2.vo.OfflineCaseDetailVO;
import com.naiterui.ehp.bs.recommend.controller.v2.vo.OnlineCaseDetailVO;
import com.naiterui.ehp.bs.recommend.vo.health.OfflineRecomMaxEndTimeVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 病历服务调用
 */
@FeignClient(name = ServiceNameConstants.EMR, configuration = FeignConfiguration.class)
public interface IEmrFeignClient {

    @RequestMapping("/record/patient/if/chinese")
    Boolean ifChinese(@RequestParam("doctorId") Long doctorId, @RequestParam("patientId") Long patientId);

    @RequestMapping("/inner/medicalRecord/get")
    MedicalRecordBO getMedicalRecord(@RequestParam("doctorId") Long doctorId, @RequestParam("patientId") Long patientId,
                                     @RequestParam("chineseMedicine") Integer chineseMedicine);

    @GetMapping("/inner/medicalRecord/checkExistRecord")
    boolean checkPatientIfExistRecord(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("doctorId") Long doctorId, @RequestParam("chineseMedicine") Integer chineseMedicine);

    @PostMapping("/inner/medicalRecord/case/save")
    boolean firstSaveCaseRecord(@RequestBody DrCaseParams drCaseParams, @RequestParam("chineseMedicine") Integer chineseMedicine);

    @GetMapping("/inner/medicalRecord/invalidByRecomId")
    Boolean invalidByRecomId(@RequestParam("recomId") Long recomId);

    @GetMapping("/inner/checklist/getPresChecklist")
    List<ChecklistSimpleVO> getCheckListInfoByPresSerialNumber(@RequestParam("serialNumber")String serialNumber);

    @PostMapping("/inner/checklist/offlineUploadChecklistFile")
    boolean offlineUploadChecklistFile(@RequestBody ChecklistClinicalDTO checklistClinicalDTO );

    @PostMapping("/inner/checklist/offline/upload")
    @ApiOperation(value = "线下上传检查单", httpMethod = "POST")
    ChecklistClinicalDTO offlineUploadChecklistFileWithGet(@RequestBody ChecklistClinicalDTO checklistClinicalDTO);

    @GetMapping("/inner/checklist/getCheckListIfUpload")
    Integer getCheckListIfUpload(@RequestParam("serialNumber")String serialNumber);

    @RequestMapping("inner/medicalRecord/addMedicalRecord")
    void addMedicalRecord(@RequestBody MedicalRecordBO bo);


    @RequestMapping("inner/medicalRecord/checkRevisitInfo")
    Boolean checkRevisitInfo(RevisitNoticeParamBO revisitNoticeParamBO);


    @RequestMapping("/inner/medicalRecord/saveDrCase")
    DrRecordIdBO saveDrCase(@RequestBody DrCaseParams params) throws BusinessException;


    @RequestMapping("/inner/medicalRecord/getDrCaseByRecomId")
    MedicalRecordDoctorBO getDrCaseByRecomId(@RequestParam Long recommendId);

    @RequestMapping("/inner/medicalRecord/updateDrCase")
    void updateDrCase (@RequestParam String recordId) throws BusinessException;

    /**
     * 批量获取线下处方的最大用药到期时间
     *
     * @param simpleIdRequestList
     * @return {@link List}<{@link OfflineRecomMaxEndTimeVO}>
     */
    @PostMapping("/inner/health-archives/offline/batchGetOfflineRecomMaxEndTime")
    List<OfflineRecomMaxEndTimeVO> batchGetOfflineRecomMaxEndTimeByUcDoctorPatientIds(@RequestBody List<SimpleIdRequest> simpleIdRequestList);

    /**
     * 批量获取医患线下处方是否建档信息
     *
     * @param doctorId   医生id
     * @param patientIds 患者id
     * @return {@link Map}<{@link String}, {@link Long}>
     */
    @PostMapping("/inner/health-archives/offline/batchGetArchive")
    Map<String, Long> batchGetIsPatientDiseaseArchiveByDoctorIdAndPatientIds(@RequestParam("doctorId") Long doctorId,
                                                                             @RequestBody Set<Long> patientIds);

    @PostMapping("/inner/health-archives/offline/getIsArchiveByUcDoctorPatientId")
    Integer getIsPatientDiseaseArchiveByUcDoctorPatientId(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId);

    /**
     * 发处方关联生成一条病历
     * @param param
     */
    @PostMapping("/inner/health-archives/relation/case")
    void saveRelationCase (@RequestBody OnlineCaseDetailVO param);

    /**
     * 线下病历详情
     * @param id
     * @return
     */
    @PostMapping("/inner/health-archives/offline/case/detail")
    OfflineCaseDetailVO getOfflineCaseDetail(@RequestParam String id);


    /**
     * 移除线下处方关联的检查单
     * @param presOfflineId
     */
    @GetMapping("/inner/checklist/remove")
    void removeChecklistInfo(@RequestParam("presOfflineId") Long presOfflineId);

    /**
     * 线上病历作废
     *
     * @param parentInstanceSn
     * @return
     */
    @PostMapping("/inner/health-archives/online/case/invalid")
    Result<Void> invalidByParentInstanceSn(@RequestParam("parentInstanceSn") String parentInstanceSn);

    @PostMapping("/inner/offline/case/v2/selectByPatientDiseaseRequestRemote")
    List<PatientDiseaseDTO> selectByPatientDiseaseRequestV2Remote(@RequestBody PatientDiseaseRequest patientDiseaseRequest);

    @GetMapping("/offline/case/recentDiagnosisInfoUc")
    List<DiagnosisVO> recentDiagnosisInfoUc(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId);

    @GetMapping("/inner/patient/getUseRequireFeeConfigDoctorIds")
    Set<Long> getUseRequireFeeConfigDoctorIds();

}
