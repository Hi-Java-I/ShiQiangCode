package com.naiterui.ehp.bs.emr.remote;

import com.drstrong.health.common.dto.prescription.ChineseDiagnosisDTO;
import com.drstrong.health.common.dto.prescription.DrStandardDiagnosisDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.PreWaitBuyAiAgentServiceMqMsg;
import com.drstrong.health.common.request.RequireFeeRequest;
import com.drstrong.health.common.response.TreatmentServiceFeeSettingLogResponse;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.naiterui.ehp.bp.bo.recommend.*;
import com.naiterui.ehp.bp.bo.recommend.chinese.UsageBO;
import com.naiterui.ehp.bp.domain.activity.ActivityRecord;
import com.naiterui.ehp.bp.support.config.FeignConfiguration;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.HealthPrescriptionProductVO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.HistoryDiagnosisParam;
import com.naiterui.ehp.bs.emr.vo.healtharchives.OfflinePrescriptionSimpleVO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.OnlinePrescriptionVO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.dto.ChineseMedicationDTO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.dto.PresOfflineRecommendDTO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.dto.PresOfflineSubmitDTO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 处方服务远程调用
 */
//@FeignClient(name = "health-recommend", url = "${ehp.domain.tuijian}", configuration = FeignConfiguration.class)
@FeignClient(name = "health-recommend", configuration = FeignConfiguration.class)
public interface IRecommendFeignClient {

    @PostMapping("inner/diagnosis/findByNames")
    List<DiagnosisBO> getDiagnosisByNames(@RequestBody List<String> diagnosis);

    @PostMapping("inner/diagnosis/findByNamesChinese")
    List<DiagnosisBO> findByNamesChinese(@RequestBody List<String> diagnosis);

    @PostMapping("inner/diagnosis/gb21/findChineseDiagnosisByIds")
    List<DiagnosisBO> findChineseDiagnosisByIds(@RequestBody List<Long> ids);

    @GetMapping("inner/diagnosis/findLastDiagnosisList")
    List<DiagnosisBO> findLastDiagnosisList(@RequestParam("doctorId") Long doctorId,
                                            @RequestParam("patientId") Long patientId,
                                            @RequestParam("ifChinese") Integer ifChinese);

    @GetMapping("inner/diagnosis/findLastDiagnosisListPatientMerge")
    List<DiagnosisBO> findLastDiagnosisListPatientMerge(@RequestParam("doctorId") Long doctorId,
                                                        @RequestParam("ucPatientId") Long ucPatientId,
                                                        @RequestParam("ifChinese") Integer ifChinese);

    @GetMapping("inner/diagnosis/findLastDiagnosisListAndPatientInfo")
    PatientInfoAndDiagnosisBO findLastDiagnosisListAndPatientInfo(@RequestParam("doctorId") Long doctorId,
                                                                  @RequestParam("ucPatientId") Long ucPatientId,
                                                                  @RequestParam("ifChinese") Integer ifChinese,
                                                                  @RequestParam(value = "businessType", required = false) Integer businessType,
                                                                  @RequestHeader("_v") String _v);

    @GetMapping("inner/diagnosis/findLastDiagnosisListAndPatientInfo/v2")
    PatientInfoAndDiagnosisBO findLastDiagnosisListAndPatientInfoV2(@RequestParam("doctorId") Long doctorId,
                                                                  @RequestParam("ucPatientId") Long ucPatientId,
                                                                  @RequestParam("ifChinese") Integer ifChinese,
                                                                  @RequestParam(value = "businessType", required = false) Integer businessType,
                                                                  @RequestParam(value = "patientProfileId") Long patientProfileId,
                                                                  @RequestHeader("_v") String _v);

    @GetMapping("inner/activity/getPresIfExistActivity")
    Map<Long, Integer> getPresIfExistActivity(@RequestParam("presIds") List<Long> presIds, @RequestParam("prescriptionType") Integer prescriptionType);

    @GetMapping("inner/activity/getPresActivityRelation")
    ActivityRecord getPresActivityRelation(@RequestParam("serialNumber") String serialNumber);


    @RequestMapping("inner/rebuy/notice/removeUnsend")
    void removeUnsend(@RequestParam Long patientId, @RequestParam String visitTime) throws BusinessException;

    @RequestMapping("inner/diagnosis/standard/list")
    RecomDiagnosisBO getStandardDiagnosisList(@RequestBody RecomDiagnosisParamBO recomDiagnosisParamBO);

    @GetMapping("inner/diagnosis/findLastRecomUsage")
    UsageBO findLastRecomUsage(@RequestParam("doctorId") Long doctorId,
                               @RequestParam("patientId") Long patientId,
                               @RequestParam("recomType") Integer recomType);

    /**
     * 保存历史诊断
     * @param param
     */
    @PostMapping("inner/diagnosis/history/save")
    void saveHistoryDiagnosis(@RequestBody HistoryDiagnosisParam param);

    /**
     * 关联生成线下处方
     * @param param
     */
//    返回结果转换有问题暂时注释掉
//    @PostMapping("/inner/offline-prescription/save")
//    CommonResponse<String> saveOfflinePrescription(@RequestBody PresOfflineSubmitDTO param);

    /**
     * 关联生成线下处方
     * @param param
     */
    @PostMapping("/inner/offline-prescription/emrSave")
    String emrSaveOfflinePrescription(@RequestBody PresOfflineSubmitDTO param);

    @PostMapping("/inner/offline-prescription/emr/save")
    PresOfflineRecommendDTO emrSaveOfflineRecommend(@RequestBody PresOfflineRecommendDTO presOfflineRecommendDTO);

    /**
     * 校验是否发送过随访
     * @param caseIds
     * @return
     */
    @PostMapping("/inner/offline-prescription/checkSurvey")
    List<String> checkSurvey(@RequestBody List<String> caseIds);


    /**
     * 更新、删除关联线下处方
     * @param param
     */
    @PostMapping("/inner/offline-prescription/update")
    void updateOfflinePrescription(@RequestBody PresOfflineSubmitDTO param);

    @ApiOperation("删除关联线下处方，只做删除用")
    @PostMapping("/inner/offline-prescription/emr/update")
    PresOfflineRecommendDTO emrUpdateOfflinePrescription(@RequestBody PresOfflineRecommendDTO param);

    /**
     * 获取处方笺
     * @param param
     */
    @PostMapping("/inner/offline-prescription/getSerialNumber")
    String getSerialNumber(@RequestBody PresOfflineSubmitDTO param);
    /**
     * 根据skuId获取中药药材信息
     * @param skuIds
     * @return
     */
    @PostMapping("/inner/prescription/chinese-medication")
    List<ChineseMedicationDTO> getChineseMedication(@RequestBody List<Long> skuIds, @RequestParam("agencyId")Integer agencyId);


    @GetMapping("/inner/recom/list/get")
    List<MedicationRecomBO> getRecomList(@RequestParam String recomIds);

    @GetMapping("inner/recom/get")
    MedicationRecomBO getRecom(@RequestParam Long recomId);

    /**
     * 根据处方笺获取线下处方
     */
    @GetMapping("/inner/offline-prescription/getRecommend/serialNumber")
    OfflinePrescriptionSimpleVO getRecommendBySerialNumber(@RequestParam("serialNumber") String serialNumber);

    /**
     * new
     * 线上处方列表
     *
     * @param recommendIdList
     * @return
     */
    @PostMapping("/inner/prescription/online/list")
    List<OnlinePrescriptionVO> getOnlinePrescriptionList(@RequestBody List<Long> recommendIdList);

    /**
     * 健康辅助方列表
     * new
     */
    @PostMapping("/inner/health/prescription/health/aid/List")
    List<HealthPrescriptionProductVO> getHealthPrescriptionListByIdList(@RequestBody List<Long> idList);

    @PostMapping("/inner/diagnosis/western/search")
    Set<String> findWesternDiagnosisByNames(@RequestBody Set<String> diagnosisNames);

    @PostMapping("/inner/diagnosis/western/search-by-id")
    Map<String, Long> findWesternDiagnosisByIds(@RequestBody Set<Long> diagnosisIds);

    /**
     * 获取患者线上病历是否建档
     *
     * @param ucDoctorId  医生用户中心id
     * @param ucPatientId 患者用户中心id
     * @return <{@link Integer}>
     */
    @GetMapping("inner/drugremind/getIsDrugArchiveByUcDoctorPatientId")
    Integer getIsDrugArchiveByUcDoctorPatientId(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                @RequestParam("ucPatientId") Long ucPatientId);




    @ApiOperation("根据IDs 查询 病症表")
    @PostMapping("inner/diagnosis/selectDrStandardDiagnosisDTOByIds")
    @ResponseBody
    List<DrStandardDiagnosisDTO> selectDrStandardDiagnosisDTOByIds(@RequestBody Set<Long> ids);

    @ApiOperation("根据IDs 查询 中医病症表")
    @PostMapping("inner/diagnosis/selectChineseDiagnosisDTOByIds")
    @ResponseBody
    List<ChineseDiagnosisDTO> selectChineseDiagnosisDTOByIds(@RequestBody Set<Long> ids);

    /**
     * 获取业务时间到现在患者线上病历是否建档
     *
     * @param ucDoctorId  医生用户中心id
     * @param ucPatientId 患者用户中心id
     * @param businessTimeTimeStamp 业务时间时间戳
     * @return <{@link Integer}>
     */
    @GetMapping("inner/drugremind/getIsDrugArchiveByUcDoctorPatientIdBusinessTime")
    Integer getIsDrugArchiveByUcDoctorPatientIdBusinessTime(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                            @RequestParam("ucPatientId") Long ucPatientId,
                                                            @RequestParam("businessTimeTimeStamp") Long businessTimeTimeStamp);

    /**
     * 查询48小时内医患开具的审核通过的未失效的复诊预约信息
     *
     * @return
     */
    @PostMapping("inner/prescription/reserveInfo/last")
    CureReserveInfoResponse getLastReserveInfo(@RequestParam("doctorId") Long doctorId, @RequestParam("patientId") Long patientId);

    @GetMapping("/inner/diagnosis/recentDiagnosisInfo")
    Map<Date, List<DiagnosisVO>> recentDiagnosisInfo(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId);

    @ApiOperation("校验是否存在治疗方案（排除健康辅助方）")
    @GetMapping("/inner/recommend/prescription-instance-relation/checkExistByTreatment")
    @ResponseBody
    Boolean checkExistByTreatment(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId);

    @PostMapping("/inner/medication/require/getFee")
    @ApiOperation("获取续方时问诊费和诊疗费")
    @ResponseBody
    TreatmentServiceFeeSettingLogResponse getFee(@RequestBody RequireFeeRequest request);

    @ApiOperation("查询就诊人ID 根据instanceSn")
    @GetMapping("/inner/recommend/prescription-instance-relation/profileIdByInstanceSn")
    @ResponseBody
    Long profileIdByInstanceSn(@RequestParam("instanceSn") String instanceSn);

    @PostMapping("/inner/recommend/ai/saveAiAgentAndMsgSendCommonService")
    Result<Void> saveAiAgentAndMsgSendCommonService(@RequestBody PreWaitBuyAiAgentServiceMqMsg aiAgentServiceMqMsg);
}
